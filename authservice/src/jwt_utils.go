package main

import (
	"crypto/ed25519"
	"fmt"
	"os"

	"github.com/golang-jwt/jwt/v5"
	"github.com/joho/godotenv"
)

func InitTokenData() error {
	err := godotenv.Load("common_vars.env")
	fatality(err)
	//	init PrivateKey
	prKeyPath = os.Getenv("PR_KEY_PATH")

	prKeyFileBytes, err := os.ReadFile(prKeyPath)
	fatality(err)

	prKeyAny, err := jwt.ParseEdPrivateKeyFromPEM(prKeyFileBytes)
	prKey, ok := prKeyAny.(ed25519.PrivateKey)
	if !ok {
		return fmt.Errorf("Expected ed25519.PrivateKey, got %T", prKey)
	}

	privateKey = prKey

	//	init public key
	pubKeyPath = os.Getenv("PUB_KEY_PATH")

	pubKeyFileBytes, err := os.ReadFile(pubKeyPath)
	fatality(err)

	pubKeyAny, err := jwt.ParseEdPublicKeyFromPEM(pubKeyFileBytes)
	fatality(err)

	pubKey, ok := pubKeyAny.(ed25519.PublicKey)
	if !ok {
		return fmt.Errorf("Expected ed25519.PublicKey, got %T", pubKey)
	}

	publicKey = pubKey
	fatality(err)

	return nil
}
