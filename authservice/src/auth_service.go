package main

import (
	"context"
	"encoding/base64"
	"fmt"
	"test/go_progs/db"
	"time"

	"github.com/golang-jwt/jwt/v5"
	"github.com/jackc/pgx/v5"
	"golang.org/x/crypto/bcrypt"
	"google.golang.org/protobuf/proto"
)

type AuthService struct {
	pgdb *db.Postgres
	UnimplementedAuthServiceServer
}

func (h AuthService) AuthenticateUser(ctx context.Context, req *AuthRequest) (*AuthResponse, error) {

	pwdSelectStr := `SELECT password FROM users WHERE users.username = $1;`

	pool := h.pgdb.Pool

	row := pool.QueryRow(ctx, pwdSelectStr, req.GetUsername())
	var pwdHash string
	if scanErr := row.Scan(&pwdHash); scanErr == pgx.ErrNoRows {
		return nil, fmt.Errorf("[ERROR]: %w", scanErr)
	}

	equals := bcrypt.CompareHashAndPassword([]byte(pwdHash), []byte(req.GetPassword()))

	if equals != nil {
		resp := &AuthResponse{
			AuthenticationSucceeded: proto.Bool(true),
			Token:                   nil,
		}
		return resp, nil
	}

	// password hash matches the password, generate a token and return.
	claims := jwt.MapClaims{
		"aud": "a microservice instance",
		"iss": "AuthService",
		"iat": time.Now().Unix(),
		"kid": base64.RawURLEncoding.EncodeToString(publicKey[:len(publicKey)/2]), // praying no collisions
		"exp": time.Now().Unix() + int64(60),
	}
	token := jwt.NewWithClaims(&jwt.SigningMethodEd25519{}, claims)

	signedToken, err := token.SignedString(privateKey)
	if err != nil {
		return nil, fmt.Errorf("[ERROR]: %w", err)
	}
	var tokenRes *AuthResponse = &AuthResponse{
		AuthenticationSucceeded: proto.Bool(true),
		Token:                   proto.String(signedToken),
	}
	return tokenRes, nil
}
