package main

import (
	"bytes"
	"context"
	"crypto/subtle"
	"encoding/json"
	"errors"
	"io"
	"log"
	"net/http"
	"net/url"
	"os"
	"strings"
	"sync"
	"time"
)

const (
	maxRequestBytes = 64 * 1024
	maxResponseBytes = 2 * 1024 * 1024
	maxMessages = 40
	maxMessageBytes = 16 * 1024
	requestsPerMinute = 30
)

type config struct {
	providerKey string
	deviceTokens []string
	model string
	upstream string
}

type chatRequest struct {
	Messages []json.RawMessage `json:"messages"`
}

type rateLimiter struct {
	mu sync.Mutex
	requests map[string][]time.Time
	limit int
	window time.Duration
}

func newRateLimiter(limit int, window time.Duration) *rateLimiter {
	return &rateLimiter{requests: make(map[string][]time.Time), limit: limit, window: window}
}

func (l *rateLimiter) allow(key string, now time.Time) bool {
	l.mu.Lock()
	defer l.mu.Unlock()
	cutoff := now.Add(-l.window)
	recent := l.requests[key][:0]
	for _, at := range l.requests[key] {
		if at.After(cutoff) { recent = append(recent, at) }
	}
	if len(recent) >= l.limit {
		l.requests[key] = recent
		return false
	}
	l.requests[key] = append(recent, now)
	return true
}

func loadConfig() (config, error) {
	key := strings.TrimSpace(os.Getenv("OPENAI_API_KEY"))
	rawTokens := strings.TrimSpace(os.Getenv("LUMEN_DEVICE_TOKENS"))
	if key == "" { return config{}, errors.New("OPENAI_API_KEY is required") }
	if rawTokens == "" { return config{}, errors.New("LUMEN_DEVICE_TOKENS is required") }
	tokens := make([]string, 0)
	for _, token := range strings.Split(rawTokens, ",") {
		token = strings.TrimSpace(token)
		if len(token) >= 32 { tokens = append(tokens, token) }
	}
	if len(tokens) == 0 { return config{}, errors.New("at least one device token (32+ characters) is required") }
	model := strings.TrimSpace(os.Getenv("LUMEN_MODEL"))
	if model == "" { model = "gpt-4o-mini" }
	upstream := strings.TrimSpace(os.Getenv("OPENAI_CHAT_COMPLETIONS_URL"))
	if upstream == "" { upstream = "https://api.openai.com/v1/chat/completions" }
	parsed, err := url.Parse(upstream)
	if err != nil || parsed.Scheme != "https" || parsed.Hostname() != "api.openai.com" || parsed.User != nil {
		return config{}, errors.New("upstream must be an HTTPS OpenAI API URL")
	}
	return config{providerKey:key, deviceTokens:tokens, model:model, upstream:upstream}, nil
}

func main() {
	cfg, err := loadConfig()
	if err != nil { log.Fatal(err) }
	limiter := newRateLimiter(requestsPerMinute, time.Minute)
	mux := http.NewServeMux()
	mux.HandleFunc("/health", func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodGet { http.Error(w, "method not allowed", http.StatusMethodNotAllowed); return }
		writeJSON(w, http.StatusOK, map[string]any{"status":"ok", "service":"lumen-gateway"})
	})
	mux.Handle("/v1/chat", auth(cfg, limiter, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost { http.Error(w, "method not allowed", http.StatusMethodNotAllowed); return }
		if !strings.HasPrefix(strings.ToLower(r.Header.Get("Content-Type")), "application/json") {
			writeJSON(w, http.StatusUnsupportedMediaType, map[string]string{"error":"application/json required"}); return
		}
		r.Body = http.MaxBytesReader(w, r.Body, maxRequestBytes)
		decoder := json.NewDecoder(r.Body)
		decoder.DisallowUnknownFields()
		var input chatRequest
		if err := decoder.Decode(&input); err != nil || len(input.Messages) == 0 || len(input.Messages) > maxMessages {
			writeJSON(w, http.StatusBadRequest, map[string]string{"error":"invalid chat request"}); return
		}
		var trailing any
		if err := decoder.Decode(&trailing); err != io.EOF {
			writeJSON(w, http.StatusBadRequest, map[string]string{"error":"request must contain one JSON object"}); return
		}
		for _, raw := range input.Messages {
			if len(raw) == 0 || len(raw) > maxMessageBytes {
				writeJSON(w, http.StatusBadRequest, map[string]string{"error":"message size invalid"}); return
			}
			var msg struct { Role string `json:"role"`; Content json.RawMessage `json:"content"` }
			if json.Unmarshal(raw, &msg) != nil || (msg.Role != "system" && msg.Role != "user" && msg.Role != "assistant") || len(msg.Content) == 0 || string(msg.Content) == "null" {
				writeJSON(w, http.StatusBadRequest, map[string]string{"error":"invalid message"}); return
			}
		}
		body, _ := json.Marshal(map[string]any{"model":cfg.model, "messages":input.Messages})
		ctx, cancel := context.WithTimeout(r.Context(), 50*time.Second)
		defer cancel()
		req, err := http.NewRequestWithContext(ctx, http.MethodPost, cfg.upstream, bytes.NewReader(body))
		if err != nil { writeJSON(w, http.StatusInternalServerError, map[string]string{"error":"upstream request unavailable"}); return }
		req.Header.Set("Content-Type","application/json")
		req.Header.Set("Authorization","Bearer "+cfg.providerKey)
		client := &http.Client{Timeout:50*time.Second, CheckRedirect:func(_ *http.Request, _ []*http.Request) error { return http.ErrUseLastResponse }}
		resp, err := client.Do(req)
		if err != nil { writeJSON(w, http.StatusBadGateway, map[string]string{"error":"AI provider unavailable"}); return }
		defer resp.Body.Close()
		data, err := io.ReadAll(io.LimitReader(resp.Body, maxResponseBytes+1))
		if err != nil || len(data) > maxResponseBytes { writeJSON(w, http.StatusBadGateway, map[string]string{"error":"AI provider response unavailable"}); return }
		if resp.StatusCode < 200 || resp.StatusCode >= 300 {
			writeJSON(w, http.StatusBadGateway, map[string]string{"error":"AI provider rejected the request"}); return
		}
		w.Header().Set("Content-Type","application/json")
		w.WriteHeader(http.StatusOK)
		_, _ = w.Write(data)
	})))
	addr := os.Getenv("LUMEN_LISTEN_ADDR")
	if addr == "" { addr = ":8080" }
	server := &http.Server{Addr:addr, Handler:securityHeaders(mux), ReadHeaderTimeout:5*time.Second, ReadTimeout:10*time.Second, WriteTimeout:60*time.Second, IdleTimeout:60*time.Second}
	log.Printf("Lumen gateway listening on %s", addr)
	log.Fatal(server.ListenAndServe())
}

func auth(cfg config, limiter *rateLimiter, next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		const prefix = "Bearer "
		header := r.Header.Get("Authorization")
		if !strings.HasPrefix(header, prefix) {
			writeJSON(w, http.StatusUnauthorized, map[string]string{"error":"device authorization required"}); return
		}
		token := strings.TrimSpace(strings.TrimPrefix(header,prefix))
		valid := false
		for _, registered := range cfg.deviceTokens {
			if len(token) == len(registered) && subtle.ConstantTimeCompare([]byte(token), []byte(registered)) == 1 { valid = true }
		}
		if !valid {
			writeJSON(w, http.StatusUnauthorized, map[string]string{"error":"device authorization required"}); return
		}
		if !limiter.allow(token, time.Now()) {
			w.Header().Set("Retry-After", "60")
			writeJSON(w, http.StatusTooManyRequests, map[string]string{"error":"device request limit reached"}); return
		}
		next.ServeHTTP(w,r)
	})
}

func securityHeaders(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("X-Content-Type-Options","nosniff")
		w.Header().Set("Cache-Control","no-store")
		w.Header().Set("Referrer-Policy","no-referrer")
		next.ServeHTTP(w,r)
	})
}

func writeJSON(w http.ResponseWriter, status int, value any) {
	w.Header().Set("Content-Type","application/json")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(value)
}
