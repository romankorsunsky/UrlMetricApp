create database "urldb"
encoding "UTF8";

create table Users(
    id uuid,
    constraint user_pkey primary key (id)
    );

create table Links(
    id uuid primary key,
    user_id uuid not null,
    short_link varchar(27) unique,
    long_link varchar(2048) not null,
    constraint user_fky foreign key (user_id) references Users(id) on delete cascade
);

create table Roles(
    id serial primary key,
    name varchar(64) not null unique
);

create table Users_Roles(
    user_id uuid not null,
    role_id integer not null,
    primary key (user_id,role_id),
    constraint user_fkey foreign key (user_id) references Users(id) on delete cascade,
    constraint role_fkey foreign key (role_id) references Roles(id) on delete cascade
);