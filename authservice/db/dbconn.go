package db

import (
	"context"
	"fmt"
	"log"
	"os"
	"sync"

	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/joho/godotenv"
)

type Postgres struct {
	Pool *pgxpool.Pool
}

var (
	DbInstance *Postgres
	doOnce     sync.Once
)

func InitDbConn(ctx context.Context) (*Postgres, error) {
	doOnce.Do(
		func() {
			err := godotenv.Load("../db/conn_params.env")
			if err != nil {
				fmt.Printf("%s Couldn't load connection arguments", err)
			}
			host := os.Getenv("POSTGRES_HOST")
			port := os.Getenv("POSTGRES_PORT")
			username := os.Getenv("POSTGRES_USER")
			password := os.Getenv("POSTGRES_PASSWORD")
			dbname := os.Getenv("POSTGRES_DB")
			ssl_mode := os.Getenv("SSL_MODE")

			dsn := fmt.Sprintf("postgres://%s:%s@%s:%s/%s?sslmode=%s",
				username, password, host, port, dbname, ssl_mode)
			pool, err := pgxpool.New(ctx, dsn)
			if err != nil {
				log.Printf("%s\n", "couldn't obtain pool")
				log.Printf("%v\n", err)
			}

			DbInstance = &Postgres{
				Pool: pool,
			}
		},
	)
	//	check we can actually reach the db cluster/instance
	err := DbInstance.Pool.Ping(ctx)
	if err != nil {
		log.Printf("%s\n", "Ping health check resulted in error")
		return nil, fmt.Errorf("Failed DB init")
	}

	return DbInstance, nil
}
