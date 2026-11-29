package main

import (
	context "context"
	"log"
	"net"
	"os"
	"test/go_progs/db"

	"google.golang.org/grpc"
)

const (
	EC_ONE int = 1
)

func main() {
	_, err := db.InitDbConn(context.Background())

	if err != nil {
		log.Printf("couldn't init DB connection")
		os.Exit(1)
	}
	// err = InitTokenData()
	// fatality(err)

	initServer()
}

func initServer() {
	regService := &RegisterService{pgdb: db.DbInstance}
	authService := &AuthService{pgdb: db.DbInstance}
	jwksService := &JwksService{Key: publicKey}

	// creds, err := initTlsCreds()

	// if err != nil {
	// 	log.Print(err)
	// }

	listener, err := net.Listen("tcp", ":9090")
	if err != nil {
		log.Print(err)
	}
	grpcServer := grpc.NewServer()
	RegisterAuthServiceServer(grpcServer, authService)
	RegisterRegServiceServer(grpcServer, regService)
	RegisterJwksServiceServer(grpcServer, jwksService)

	grpcServer.Serve(listener)
}

func fatality(err error) {
	if err != nil {
		panic(err.Error())
	}
}
