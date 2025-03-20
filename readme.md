<p align="center">
    <img alt="Tudu" width="100" src="./.readme/logo.svg">
</p>

<div align="center">
    <h1>Tudu</h1>
    <p>Lightweight Task Management Service</p>
</div>

<p align="center">
    <img src="https://img.shields.io/github/languages/code-size/s4shibam/tudu?style=flat-square" alt="Code Size">
    <img src="https://img.shields.io/github/license/s4shibam/tudu?style=flat-square" alt="License">
    <img src="https://img.shields.io/github/stars/s4shibam/tudu?style=flat-square&logo=github" alt="Stars">
</p>

<br />

## ⚡ Introduction

Tudu is a lightweight task management service. It provides todo management so users can create, organize, search, update, and delete their own tasks in a secure and structured way.

## ✨ Features

- Register and log in users with JWT-based authentication
- Hash passwords securely using BCrypt
- Fetch the currently authenticated user profile
- Create, read, update, and delete todos
- Filter todos by status
- Search todos by title or description
- Paginate todo lists with one-based page numbers
- Return consistent API responses for success and error cases
- Run locally with PostgreSQL using Docker Compose

## ⚙️ Tech Stack

- Java
- Spring Boot
- Spring Web MVC
- Spring Security
- Spring Data JPA
- PostgreSQL
- Maven

## 📦 Other Libraries and Tools

- JJWT
- Lombok
- H2 Database
- Docker Compose
- SLF4J / Logback

## 🎯 Goals

- [x] Build JWT-based authentication with register and login flows
- [x] Build secured profile APIs for the authenticated user
- [x] Build todo CRUD APIs scoped to the logged-in user
- [x] Add filtering, search, and pagination for todo listing
- [x] Use PostgreSQL with Docker Compose for local development
- [x] Keep a layered Spring Boot structure with controllers, services, repositories, DTOs, and entities
- [x] Add centralized exception handling with consistent API responses

## Diagram

![ERD](./.readme/erd.png)

## 👋🏻 Contact

[![Linkedin](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/s4shibam)
[![Twitter](https://img.shields.io/badge/Twitter-00ACEE?style=for-the-badge&logo=twitter&logoColor=white)](https://twitter.com/s4shibam)
