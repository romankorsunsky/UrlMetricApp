create database "authdb"
with encoding "UTF8";

create table Users(
    id uuid not null default uuidv7(),
    username varchar(32) not null unique ,
    password varchar(128) not null,
    email varchar(48) not null unique,
    created_at timestamp without time zone default now(),
    constraint user_pkey primary key (id)
);