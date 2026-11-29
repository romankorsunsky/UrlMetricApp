package main

import (
	"context"
	"fmt"

	"test/go_progs/db"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5/pgtype"
	"golang.org/x/crypto/bcrypt"
	"google.golang.org/protobuf/proto"
)

type RegisterService struct {
	pgdb *db.Postgres
	UnimplementedRegServiceServer
}

func (h RegisterService) RegisterUser(ctx context.Context, req *RegistrationReq) (*RegistrationResponse, error) {
	var pwd_len int = len(req.GetPassword())
	if pwd_len < 12 || pwd_len > 36 {

		return nil, fmt.Errorf("%s\n", "[ERROR]: password must be between 12 and 36 chars long.")
	}

	hashed, cerr := bcrypt.GenerateFromPassword([]byte(req.GetPassword()), 10)

	if cerr != nil {
		return nil, fmt.Errorf("[ERROR] couldn't hash password \n,%w", cerr)
	}
	addUserQueryStr := `INSERT INTO users(username,password,email) VALUES
				($1,$2,$3) RETURNING id, created_at;`

	pool := h.pgdb.Pool

	var id uuid.UUID
	var created_at pgtype.Timestamp
	queryErr := pool.QueryRow(
		ctx,
		addUserQueryStr, //	query string
		req.GetUsername(),
		hashed,
		req.GetEmail()).Scan(&id, &created_at)
	if queryErr != nil {
		return nil, fmt.Errorf("%s\n: %w", "[ERROR]: on query execution:", queryErr)
	}
	var resp RegistrationResponse
	resp.Success = proto.Bool(true)
	resp.CretedAt = proto.Int64(created_at.Time.Unix())
	resp.Userid = proto.String(id.String())
	return &resp, nil
}
