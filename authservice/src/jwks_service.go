package main

import (
	"context"
	"crypto/ed25519"
	"encoding/base64"
	"time"

	"google.golang.org/protobuf/proto"
)

type JwksService struct {
	UnimplementedJwksServiceServer
	Key ed25519.PublicKey
}

// having the .pub key hardcoded is bad, need some
// automation to check for updated key from time to time
func (h *JwksService) RefreshPublicKey() error {
	//TODO
	return nil
}
func (h *JwksService) GetJwks(ctx context.Context, _ *JwksRequest) (*JwksResponse, error) {
	keyBytes := h.Key
	key := &JwkKey{
		Kty: proto.String("OKP"),
		Crv: proto.String("Ed25519"),
		Kid: proto.String(base64.RawStdEncoding.EncodeToString(keyBytes)[:len(keyBytes)/2]),
		X:   proto.String(base64.RawURLEncoding.EncodeToString(keyBytes)),
		Exp: proto.Int64(time.Now().Unix() + int64(3600)), //	1 hour lifetime
	}

	keyResp := &JwksResponse{
		Keys: []*JwkKey{
			key,
		},
	}
	return keyResp, nil
}

// could init the keys using ed25519.GenerateKey(rand io.Reader) which returns (PublicKey, PrivateKey, error)
var (
	privateKey ed25519.PrivateKey
	publicKey  ed25519.PublicKey
	prKeyPath  string
	pubKeyPath string
)
