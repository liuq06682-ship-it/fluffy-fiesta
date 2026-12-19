package main

import (
	"bytes"
	"context"
	"encoding/json"
	"errors"
	"io"
	"log"
	"net/http"
	"os"
	"strings"
	"time"
)

type config struct {
	providerKey string
	deviceTokens map[string]bool
	model string
	upstream string
}

type chatRequest struct {
	Messages []json.RawMessage `json:"messages"`
}

func loadConfig() (config, error) {
	key := strings.TrimSpace(os.Getenv("OPENAI_API_KEY"))
	rawTokens := strings.TrimSpace(os.Getenv("LUMEN_DEVICE_TOKENS"))
	if key == "" { return config{}, errors.New("OPENAI_API_KEY is required") }
	if rawTokens == "" { return config{}, errors.New("LUMEN_DEVICE_TOKENS is required") }
	tokens := map[string]bool{}
	for _, token := range strings.Split(rawTokens, ",") {
		token = strings.TrimSpace(token)
		if len(token) >= 32 { tokens[token] = true }
	}
	if len(tokens) == 0 { return config{}, errors.New("at least one device token (32+ characters) is required") }
	model := strings.TrimSpace(os.Getenv("LUMEN_MODEL"))
	if model == "" { model = "gpt-4o-mini" }
	upstream := strings.TrimSpace(os.Getenv("OPENAI_CHAT_COMPLETIONS_URL"))
	if upstream == "" { upstream = "https://api.openai.com/v1/chat/completions" }
	return config{providerKey:key, deviceTokens:tokens, model:model, upstream:upstream}, nil
}

func main() {
	cfg, err := loadConfig()
	if err != nil { log.Fatal(err) }
	mux := http.NewServeMux()
	mux.HandleFunc("/health", func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodGet { http.Error(w, "method not allowed", http.StatusMethodNotAllowed); return }
		writeJSON(w, http.StatusOK, map[string]any{"status":"ok", "service":"lumen-gateway", "providerConfigured":true})
	})
	mux.Handle("/v1/chat", auth(cfg, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost { http.Error(w, "method not allowed", http.StatusMethodNotAllowed); return }
		r.Body = http.MaxBytesReader(w, r.Body, 64*1024)
		var input chatRequest
		decoder := json.NewDecoder(r.Body)
		decoder.DisallowUnknownFields()
		if err := decoder.Decode(&input); err != nil || len(input.Messages) == 0 {
			writeJSON(w, http.StatusBadRequest, map[string]string{"error":"invalid chat request"}); return
		}
		for _, msg := range input.Messages {
			var obj map[string]json.RawMessage
			if json.Unmarshal(msg, &obj) != nil || len(obj) == 0 {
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
		client := &http.Client{Timeout:50*time.Second}
		resp, err := client.Do(req)
		if err != nil { writeJSON(w, http.StatusBadGateway, map[string]string{"error":"AI provider unavailable"}); return }
		defer resp.Body.Close()
		data, err := io.ReadAll(io.LimitReader(resp.Body, 2*1024*1024))
		if err != nil { writeJSON(w, http.StatusBadGateway, map[string]string{"error":"AI provider response unavailable"}); return }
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

func auth(cfg config, next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		const prefix = "Bearer "
		header := r.Header.Get("Authorization")
		if !strings.HasPrefix(header, prefix) || !cfg.deviceTokens[strings.TrimSpace(strings.TrimPrefix(header,prefix))] {
			writeJSON(w, http.StatusUnauthorized, map[string]string{"error":"device authorization required"}); return
		}
		next.ServeHTTP(w,r)
	})
}

func securityHeaders(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("X-Content-Type-Options","nosniff")
		w.Header().Set("Cache-Control","no-store")
		next.ServeHTTP(w,r)
	})
}

func writeJSON(w http.ResponseWriter, status int, value any) {
	w.Header().Set("Content-Type","application/json")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(value)
}
