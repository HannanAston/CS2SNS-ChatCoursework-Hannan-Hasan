# CS2SNS Chat Coursework – Hannan & Hasan

Members: 

- Abdul Hannan (240055257)

- Hasan Waheed (240184904)

## Design Diagram (Figure 1)

![design diagram](images/diagram.png)

## Requirements

- JDK 17 or newer (`java -version`)

## How to compile

Run from the project folder:

```
javac -d bin src\chat\server\*.java src\chat\client\*.java
```
Compiles server and client folders into the bin directory.

## How to run

Start the server first:

```
java -cp bin chat.server.ChatServer
```

Then start a client in a new terminal. Repeat for each extra user:

```
java -cp bin chat.client.ChatClient
```

The server listens on TCP port 2223. Press `Ctrl+C` to stop either program.

## Description

- `main` always compiles and runs.

- Server lisens for connections on port 2223
- Multiple clients can run using their own threads, cleint takes host IP as an argument on client launch. If left blank points to localhost.
- In a terminal, a client can be launched using: java -cp bin chat.client.ChatClient [some ip address : localhost]

- Users can login using username and password
- Passwords are stored as hashes
- Accounts are stored in Storeage/users.txt
- All traffic between client and server is encrypted using TLS

- type 'QUIT' to leave chat