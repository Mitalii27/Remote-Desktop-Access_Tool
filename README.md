# 🖥️ Remote Desktop System (Java, Maven)

A Java-based Remote Desktop System built using Swing and Sockets. It supports real-time screen viewing, chat, and file transfer between a client and a server — with the server deployable both locally or on a cloud platform like Microsoft Azure.

---

## 📦 Features

- ✅ Remote Desktop Viewing
- 💬 Real-time Chat between client and server
- 📁 File Sharing capability
- 🔐 Password-protected connections
- ☁️ Cloud-deployable server using Azure VM
- 🖼️ GUI built with Java Swing

---

## 🚀 Technologies Used

| Tech       | Purpose                             |
|------------|--------------------------------------|
| Java SE    | Core language                        |
| Swing      | Graphical User Interface (GUI)       |
| Sockets    | Network communication (TCP)          |
| Maven      | Project management and build tool    |
| Azure VM   | Cloud deployment for remote access   |

---

## 🛠️ Setup Instructions (Local Use)

### 🔧 Prerequisites

- Java JDK 11 or later (recommended: Adoptium JDK)
- Apache Maven
- Git (optional, for cloning)

### 📁 Folder Structure

RemoteDesktopSystem/
├── src/
│ ├── client/
│ ├── server/
│ ├── common/
├── pom.xml
├── Main.java
├── target/
│ └── remotedesktopsystem-1.0-SNAPSHOT.jar

---

### ⚙️ Build the Project

Open terminal in project folder and run:

mvn clean install

(Run Server)
java -cp target/remotedesktopsystem-1.0-SNAPSHOT.jar server.Server

(Run Client)
java -cp target/remotedesktopsystem-1.0-SNAPSHOT.jar client.Client

---

### 👨‍💻 Author
Avneet Kaur
💻 [Github](https://github.com/avneet1604)

---