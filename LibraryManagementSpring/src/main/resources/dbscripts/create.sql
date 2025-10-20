create table users(
id serial primary key,
name varchar(100) not null,
email varchar(100) not null
);

create table authors(
id serial primary key,
name varchar(100) not null
);

create table books(
    id serial primary key,
    title varchar(100) not null,
    isbn varchar(20) unique not null,
    genre varchar(50),
    author_id int not null,
    foreign key (author_id) references authors(id)
);

create table borrowedBooks(
id serial primary key,
userId int not null,
bookId int not null,
issueDate date not null,
returnDate date,
foreign key (userId) references users(id),
foreign key (bookId) references books(id)
);
