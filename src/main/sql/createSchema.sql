drop table if exists rentals;
drop table if exists courts;
drop table if exists clubs;
drop table if exists users;

create table users (
  uid serial primary key,
  name varchar(80),
  email varchar(100) unique,
  token varchar(100) unique
);

create table clubs (
  cid serial primary key,
  name varchar(80) unique,
  owner int references users(uid)
);

create table courts (
  crid serial primary key,
  name varchar(80),
  cid int references clubs(cid)
);

create table rentals (
  rid serial PRIMARY KEY,
  date timestamp,
  duration int, -- in hours
  cid int REFERENCES clubs(cid),
  uid int REFERENCES users(uid),
  crid int REFERENCES courts(crid)
);




