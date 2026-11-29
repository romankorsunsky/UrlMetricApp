package main

import (
	"crypto/tls"
	"crypto/x509"
	"fmt"
	"os"

	"google.golang.org/grpc/credentials"
)

var (
	CA_PEM          string
	SERVER_CERT_PEM string
	SERVER_PKEY_PEM string
)

func initTlsCreds() (credentials.TransportCredentials, error) {
	CA_PEM = os.Getenv("CA_PEM")
	SERVER_CERT_PEM = os.Getenv("SERVER_CERT_PEM")
	SERVER_PKEY_PEM = os.Getenv("SERVER_PKEY_PEM")
	caPEMBytes, err := os.ReadFile(CA_PEM)
	if err != nil {
		return nil, fmt.Errorf("couldn't read PEM file: %w", err)
	}

	caPool := x509.NewCertPool()
	if !caPool.AppendCertsFromPEM(caPEMBytes) {
		return nil, fmt.Errorf("couldn't parse certificates from PEM file")
	}

	serverCert, err := tls.LoadX509KeyPair(SERVER_CERT_PEM, SERVER_PKEY_PEM)

	if err != nil {
		return nil, fmt.Errorf("couldn't load pub/priv certificate keys: %w", err)
	}
	creds := credentials.NewTLS(
		&tls.Config{
			Certificates: []tls.Certificate{serverCert},
			ClientCAs:    caPool,
			ClientAuth:   tls.NoClientCert,
			MinVersion:   tls.VersionTLS13,
			NextProtos:   []string{"h2"},
		},
	)

	return creds, nil
}
