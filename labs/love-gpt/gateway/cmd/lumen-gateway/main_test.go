package main

import (
	"net/http"
	"net/http/httptest"
	"testing"
)

func TestAuthRejectsMissingToken(t *testing.T) {
	cfg := config{deviceTokens:map[string]bool{"a-very-long-test-device-token-123456":true}}
	handler := auth(cfg, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, httptest.NewRequest(http.MethodPost, "/v1/chat", nil))
	if rec.Code != http.StatusUnauthorized { t.Fatalf("got %d, want 401", rec.Code) }
}

func TestAuthAcceptsRegisteredToken(t *testing.T) {
	token := "a-very-long-test-device-token-123456"
	cfg := config{deviceTokens:map[string]bool{token:true}}
	handler := auth(cfg, http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	req := httptest.NewRequest(http.MethodPost, "/v1/chat", nil)
	req.Header.Set("Authorization","Bearer "+token)
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec,req)
	if rec.Code != http.StatusNoContent { t.Fatalf("got %d, want 204", rec.Code) }
}

func TestSecurityHeaders(t *testing.T) {
	handler := securityHeaders(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(http.StatusOK) }))
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec,httptest.NewRequest(http.MethodGet,"/health",nil))
	if rec.Header().Get("Cache-Control") != "no-store" { t.Fatal("missing no-store header") }
	if rec.Header().Get("X-Content-Type-Options") != "nosniff" { t.Fatal("missing nosniff header") }
}
