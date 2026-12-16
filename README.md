# Java Chat and File Transfer Application

## Project Overview

This project was developed for the COMP-258 Networking course taught by my favorite instructor, [@instructorzach] (https://www.github.com/instructorzach). It is a Java-based client/server application that provides real-time messaging, chatroom management and file transfer functionality using TCP socket communication.

The application extends an existing client/server framework through the implementation of additional networking functionality and a graphical user interface developed using Java Swing.

## Features

### Messaging
- Send and receive messages within chatrooms.
- Send private messages to individual users.
- Broadcast messages to all connected users using the Yell feature.
- Change usernames.
- Retrieve a list of users within the current chatroom.

### Chatroom Management
- Create and join chatrooms.
- View a list of currently active chatrooms.
- View the number of users in each chatroom.
- Automatically update active chatrooms and user populations.
- Display the client's current username and chatroom.
- Automatically remove empty chatrooms from the active room list.

### File Transfer
- Browse and select local files using JFileChooser.
- Upload files to the server.
- Retrieve and display available server files.
- Select and download files through the graphical interface.
- Automatically reconstruct downloaded files and store them locally.
- Transfer both text and binary files.

### Graphical User Interface
- Separate messaging and file transfer interfaces.
- Dedicated buttons for commonly used commands.
- Interactive chatroom and server file lists.
- Server connection management.
- Shared network connection between application views.
- Continued support for traditional text-based commands.

## Technologies Used

- Java
- Java Swing
- TCP sockets
- Java Object Serialization
- Java I/O and NIO
- Apache NetBeans
- Git and GitHub

## Application Architecture

The application follows a client/server architecture. Clients communicate with a central server, which is responsible for managing connected users, chatrooms, message distribution and file storage.

### Key Classes

| Class | Responsibility |
|---|---|
| AbstractClient | Provides the underlying client networking framework. |
| AbstractServer | Provides the underlying server networking framework. |
| ConnectionToClient | Manages individual client connections on the server. |
| ChatClient | Handles client commands, server communication and file transfers. |
| EchoServer | Processes client requests, manages chatrooms and handles file storage. |
| Envelope | Provides a serializable structure for transmitting commands and associated data. |
| ChatIF | Defines the interface for displaying client messages. |
| ClientConsole | Provides a traditional text-based client interface. |
| GUIConsole | Provides a graphical interface for messaging and file transfers. |

### Envelope Communication

The Envelope class provides a standardized structure for transmitting commands and data between the client and server.

Each Envelope contains three fields:

| Field | Description |
|---|---|
| ID | Identifies the command or requested operation. |
| Argument | Provides additional information, such as a username, chatroom or filename. |
| Contents | Contains the data associated with the operation. |

Envelopes are serialized and transmitted using Java object streams. This allows the application to transmit strings, collections and binary file contents using the same communication framework.

## Getting Started

### Prerequisites

- Java Development Kit (JDK) compatible with the project.
- Apache NetBeans IDE.

### Starting the Server

1. Clone or download the repository.
2. Open the project in Apache NetBeans.
3. Build the project.
4. Run EchoServer.java.

The server listens on port 5555 by default.

### Starting the Client

1. Run GUIConsole.java.
2. Enter the server's hostname or IP address.
3. Enter the server port.
4. Click Open to establish a connection.

When running the server and client on the same computer, the default connection settings can be used:

| Setting | Default Value |
|---|---|
| Host | 127.0.0.1 |
| Port | 5555 |
| Initial Chatroom | commons |

Multiple instances of the client can be launched to test communication between users.

## Using the Application

### Messaging

Enter a message in the message input field and click Send or press Enter to send it to the current chatroom.

The dedicated messaging buttons provide access to private messages, server-wide broadcasts, username changes and chatroom user lists.

Existing chatrooms can be selected from the active chatroom sidebar. New chatrooms can be created using the Create Room button.

### File Transfers

Click File Transfer to open the dedicated file transfer interface.

To upload a file:

1. Click Browse.
2. Select a local file.
3. Click Upload.

To download a file:

1. Refresh the available server file list if necessary.
2. Select the desired file.
3. Click Download Selected.

Click Back to Chat to return to the messaging interface without disconnecting from the server.

### File Storage

The application automatically creates the following directories when required:

| Directory | Purpose |
|---|---|
| uploads/ | Stores files uploaded to the server. |
| downloads/ | Stores files downloaded by the client. |

These directories are created relative to the respective application's working directory.

## Supported Commands

The application also supports traditional text-based commands.

| Command | Description |
|---|---|
| #setName username | Change the client's username. |
| #join room | Join or create a chatroom. |
| #pm username message | Send a private message. |
| #yell message | Broadcast a message to all connected users. |
| #who | List users in the current chatroom. |
| #rooms | Retrieve active chatrooms and their populations. |
| #ftpList | Retrieve available server files. |
| #ftpGet filename | Download a specified file. |
| #logoff | Disconnect from the server. |
| #quit | Close the client application. |

Commands are case-sensitive.

## Testing

The application was tested using multiple concurrent client connections. Testing focused on:

- Client connection and disconnection.
- Message delivery and chatroom isolation.
- Private messages and server-wide broadcasts.
- Chatroom creation and population tracking.
- Automatic chatroom list updates.
- File uploads and downloads.
- Reconstruction of text and binary files.
- Navigation between graphical interfaces.
- Input validation and exception handling.
- Regression testing of existing functionality.

## Development and Version Control

Git and GitHub were used throughout development to manage source code, track changes and integrate new functionality.

Feature branches, descriptive commits and pull requests were used to separate development tasks and support incremental implementation and testing.

## Known Limitations

- Files are transferred as complete byte arrays rather than smaller chunks.
- Uploading or downloading a file with an existing filename may overwrite the previous copy.
- The application does not implement user authentication or encrypted network communication.
- The server file list may require a manual refresh after new files are uploaded.

## Author

Tyson Bennett

COMP-258 – Networking

Developed as an academic project.
