package main

import (
	"net/http"
	"net/http/httptest"
	"testing"
	"time"
)

func testConfig() config {
	return config{deviceTokens: []string{"a-very-long-test-device-token-123456"}}
}

func TestAuthRejectsMissingToken(t *testing.T) {
	limiter := newRateLimiter(5, time.Minute)
	handler := auth(testConfig(), limiter, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, httptest.NewRequest(http.MethodPost, "/v1/chat", nil))
	if rec.Code != http.StatusUnauthorized { t.Fatalf("got %d, want 401", rec.Code) }
}

func TestAuthAcceptsRegisteredToken(t *testing.T) {
	token := "a-very-long-test-device-token-123456"
	cfg := config{deviceTokens: []string{token}}
	handler := auth(cfg, newRateLimiter(5, time.Minute), http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	req := httptest.NewRequest(http.MethodPost, "/v1/chat", nil)
	req.Header.Set("Authorization", "Bearer "+token)
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusNoContent { t.Fatalf("got %d, want 204", rec.Code) }
}

func TestAuthRateLimitsRegisteredDevice(t *testing.T) {
	token := "a-very-long-test-device-token-123456"
	limiter := newRateLimiter(1, time.Minute)
	handler := auth(config{deviceTokens: []string{token}}, limiter, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	for i, want := range []int{http.StatusNoContent, http.StatusTooManyRequests} {
		req := httptest.NewRequest(http.MethodPost, "/v1/chat", nil)
		req.Header.Set("Authorization", "Bearer "+token)
		rec := httptest.NewRecorder()
		handler.ServeHTTP(rec, req)
		if rec.Code != want { t.Fatalf("request %d: got %d, want %d", i+1, rec.Code, want) }
	}
}

func TestRateLimiterWindowExpires(t *testing.T) {
	limiter := newRateLimiter(1, time.Minute)
	now := time.Now()
	if !limiter.allow("device", now) { t.Fatal("first request should be allowed") }
	if limiter.allow("device", now.Add(30*time.Second)) { t.Fatal("second request should be limited") }
	if !limiter.allow("device", now.Add(61*time.Second)) { t.Fatal("request after window should be allowed") }
}

func TestLoadConfigRejectsNonOpenAIUpstream(t *testing.T) {
	t.Setenv("OPENAI_API_KEY", "test-secret")
	t.Setenv("LUMEN_DEVICE_TOKENS", "a-very-long-test-device-token-123456")
	t.Setenv("OPENAI_CHAT_COMPLETIONS_URL", "https://example.com/steal")
	if _, err := loadConfig(); err == nil { t.Fatal("expected non-OpenAI upstream to be rejected") }
}

func TestSecurityHeaders(t *testing.T) {
	handler := securityHeaders(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusOK) }))
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, httptest.NewRequest(http.MethodGet, "/health", nil))
	if rec.Header().Get("Cache-Control") != "no-store" { t.Fatal("missing no-store header") }
	if rec.Header().Get("X-Content-Type-Options") != "nosniff" { t.Fatal("missing nosniff header") }
	if rec.Header().Get("Referrer-Policy") != "no-referrer" { t.Fatal("missing no-referrer header") }
}
