<img src="src/main/resources/pictures/Telegram-logo.png" alt="Telegram Logo" width="150">


# JavaFx Telegram

### Introduction

This is the final project for the Advanced Programming course at Shahid Beheshti University. It is a desktop clone of the popular messaging application, Telegram, developed entirely in Java, utilizing JavaFX for the graphical user interface and PostgreSQL for data persistence.


### Objectives

Here is a list of the key software engineering and programming concepts that were implemented throughout this project:
* **Object-Oriented Programming (OOP):** Core concepts like encapsulation, inheritance, and polymorphism were used to design a modular and maintainable application structure.
* **Database Design & Integration:** A relational database schema was designed in PostgreSQL to persistently store user accounts, conversations, and message history.
* **Multithreading:** The server is fully multithreaded, capable of handling multiple client connections simultaneously. The client also uses a background thread to listen for incoming messages without freezing the user interface.
* **Socket Programming:** A custom client-server architecture was built from the ground up using Java Sockets for real-time, two-way communication.
* **GUI Design with JavaFX:** The entire graphical user interface was designed and implemented using JavaFX, featuring multiple scenes, custom components, and event handling.
* **Persistent Data Management:** Logic was implemented to save and retrieve all conversations and messages, ensuring that a user's chat history remains available across sessions.


## ✨ Features

The application boasts a rich set of features that form the core of a modern messaging app:

* **User Authentication:** Secure user sign-up and login functionality.
* **Profile Management:**
    * View and edit your profile information, including first name, last name, and bio.
    * Set and update a profile picture.
    * Choose and edit a unique username.
* **Real-Time One-on-One Messaging:**
    * A custom client-server architecture using Java Sockets enables instant message exchange between two online users.
    * Messages are displayed in a familiar chat-bubble format (sender on the right, receiver on the left).
* **Persistent Chat History:**
    * All messages are saved to the PostgreSQL database.
    * When a user logs in, their list of existing conversations is automatically loaded.
    * Opening a chat loads the entire message history for that conversation.
* **User Discovery:**
    * A dedicated "New Chat" window allows users to see a list of all other registered users.
    * Features a real-time search/filter to easily find specific users by name or username to initiate a new conversation.
* **Modern UI:**
    * A clean and intuitive user interface built with JavaFX.
    * A slide-out navigation menu for accessing profile and settings.
    * Separate, modal windows for editing profile details, ensuring a smooth user experience.

---


### Installation & Setup

1.  **Clone the repository:**
    ```sh
    git clone [https://github.com/Aria-shakouei/Telegram-clone.git](https://github.com/Aria-shakouei/Telegram-clone.git)
    ```

2.  **Configure the Database Connection:**
    Open the `Database.java` file and update the connection URL, username, and password to match your local PostgreSQL setup.

3.  **Set up the Database Schema:**
    Run the following SQL commands in your PostgreSQL database to create the necessary tables.

    <details>
    <summary>Click to view SQL Schema</summary>
    
    ```sql
    -- Users Table
    CREATE TABLE users (
        id UUID PRIMARY KEY,
        username VARCHAR(50) UNIQUE NOT NULL,
        hashed_password TEXT NOT NULL,
        first_name VARCHAR(100),
        last_name VARCHAR(100),
        country VARCHAR(100),
        country_phone_code VARCHAR(10),
        phone_number VARCHAR(20),
        profile_picture_path TEXT,
        status VARCHAR(20) DEFAULT 'ONLINE',
        bio VARCHAR(70),
        date_of_birth DATE,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
    );

    -- Conversations Table
    CREATE TABLE conversations (
        conversation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
    );

    -- Conversation Participants Table
    CREATE TABLE conversation_participants (
        conversation_id UUID NOT NULL REFERENCES conversations(conversation_id) ON DELETE CASCADE,
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        PRIMARY KEY (conversation_id, user_id)
    );

    -- Messages Table
    CREATE TABLE messages (
        message_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        conversation_id UUID NOT NULL REFERENCES conversations(conversation_id) ON DELETE CASCADE,
        sender_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        content TEXT NOT NULL,
        sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
    );
    ```
    </details>

4.  **Build the Project:**
    Open a terminal in the project's root directory and run:
    ```sh
    mvn clean install
    ```

---

## ▶️ How to Run

To test the chat functionality, you need to run **two types of applications simultaneously**: the Server and (at least) two instances of the Client.

### Step 1: Run the Server

First, you **must** start the chat server. It listens for connections and routes messages.

1.  In your IDE (e.g., IntelliJ IDEA), locate the `ChatServer.java` file.
2.  Create a separate **Run Configuration** for this class.
3.  Run the `main` method in `ChatServer.java`.
4.  A console window will appear with the message "Chat server is running...". **Do not close this console.** It must remain running in the background.

### Step 2: Run the Client Application

While the server is running, you can now launch the client(s).

1.  In your IDE, select the Run Configuration for your main application class (`Main.java`).
2.  Click the **Run** button to launch the first client window. You can sign up or log in with one user.
3.  To test the chat, you need a second client. To run another instance in IntelliJ IDEA:
    * Go to `Run > Edit Configurations...`.
    * Select the configuration for your `Main` class.
    * Check the box for **"Allow multiple instances"** and click OK.
4.  Click the **Run** button again. A second client window will open. Log in with a different user.
5.  You can now use the "New Chat" button on one client to find the other user and start a conversation!

---

## Images
<img src="src/main/resources/Screenshots/1.png"  width="500">   <img src="src/main/resources/Screenshots/2.png"  width="500">
<img src="src/main/resources/Screenshots/3.png"  width="500">   <img src="src/main/resources/Screenshots/4.png"  width="500">
<img src="src/main/resources/Screenshots/5.png"  width="400">   <img src="src/main/resources/Screenshots/6.png"  width="400">
<img src="src/main/resources/Screenshots/7.png"  width="500">  


## date & time
summer of 2025

### Course instructor: Dr.Saeed Reza Kheradpisheh
