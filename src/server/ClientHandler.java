package src.server;

import src.common.Constants;
import src.common.Message;

import java.io.*;
import java.net.Socket;

public class ClientHandler {
    private Server server;
    private Socket socket;
    private String clientName;
    private DataInputStream in;
    private DataOutputStream out;
    private boolean isRunning;
    private boolean hasControl;
    
    public ClientHandler(Server server, Socket socket) {
        this.server = server;
        this.socket = socket;
        this.clientName = "Unknown";
        this.hasControl = false;
        
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            
            isRunning = true;
            
            // Start client handler thread
            new Thread(this::handleClient).start();
        } catch (IOException e) {
            System.err.println("Error setting up client handler: " + e.getMessage());
        }
    }
    
    private void handleClient() {
        try {
            // Wait for authentication
            int messageType = in.readInt();
            
            if (messageType == Constants.MESSAGE_TYPE_AUTHENTICATION) {
                handleAuthentication();
            } else {
                close("Invalid initial message type");
                return;
            }
            
            // Main communication loop
            while (isRunning) {
                messageType = in.readInt();
                
                switch (messageType) {
                    case Constants.MESSAGE_TYPE_CHAT:
                        handleChatMessage();
                        break;
                    case Constants.MESSAGE_TYPE_FILE:
                        handleFileTransfer();
                        break;
                    case Constants.MESSAGE_TYPE_MOUSE:
                        handleMouseEvent();
                        break;
                    case Constants.MESSAGE_TYPE_KEYBOARD:
                        handleKeyboardEvent();
                        break;
                    case Constants.MESSAGE_TYPE_DISCONNECT:
                        close("Client disconnected");
                        break;
                    default:
                        break;
                }
            }
        } catch (IOException e) {
            close("Connection error: " + e.getMessage());
        }
    }
    
    private void handleAuthentication() throws IOException {
        String password = in.readUTF();
        String name = in.readUTF();
        
        // Check password
        if (!password.equals(server.getPassword())) {
            sendAuthenticationResult(false, "Invalid password");
            close("Authentication failed - wrong password");
            return;
        }
        
        // Check if name is already in use
        if (server.isNameTaken(name)) {
            sendAuthenticationResult(false, "Name already in use");
            close("Authentication failed - name already in use");
            return;
        }
        
        // Authentication successful
        clientName = name;
        sendAuthenticationResult(true, "");
        
        // Notify server
        server.clientConnected(this);
        
        // Start sending screen updates
        startScreenUpdates();
    }
    
    private void sendAuthenticationResult(boolean success, String message) throws IOException {
        out.writeBoolean(success);
        out.writeUTF(message);
        out.flush();
    }
    
    private void handleChatMessage() throws IOException {
        String message = in.readUTF();
        server.broadcastChatMessage(clientName, message);
    }
    
    private void handleFileTransfer() throws IOException {
        String fileName = in.readUTF();
        int fileSize = in.readInt();
        
        byte[] fileData = new byte[fileSize];
        in.readFully(fileData);
        
        server.broadcastFile(clientName, fileName, fileData);
    }
    
    private void handleMouseEvent() throws IOException {
        if (!hasControl) {
            return;
        }
        
        String eventType = in.readUTF();
        byte[] data = new byte[in.readInt()];
        in.readFully(data);
        
        server.handleMouseEvent(eventType, data);
    }
    
    private void handleKeyboardEvent() throws IOException {
        if (!hasControl) {
            return;
        }
        
        String eventType = in.readUTF();
        byte[] data = new byte[in.readInt()];
        in.readFully(data);
        
        server.handleKeyboardEvent(eventType, data);
    }
    
    private void startScreenUpdates() {
        new Thread(() -> {
            while (isRunning) {
                try {
                    byte[] screenData = server.getScreenshot();
                    
                    // Send screen data to client
                    out.writeInt(Constants.MESSAGE_TYPE_SCREEN);
                    out.writeInt(screenData.length);
                    out.write(screenData);
                    out.flush();
                    
                    // Control update rate
                    Thread.sleep(1000 / Constants.DEFAULT_FPS);
                } catch (IOException e) {
                    if (isRunning) {
                        close("Error sending screen updates: " + e.getMessage());
                    }
                    break;
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }
    
    public void sendChatMessage(String sender, String message) {
        try {
            out.writeInt(Constants.MESSAGE_TYPE_CHAT);
            out.writeUTF(sender);
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            close("Error sending chat message: " + e.getMessage());
        }
    }
    
    public void sendFile(String sender, String fileName, byte[] fileData) {
        try {
            out.writeInt(Constants.MESSAGE_TYPE_FILE);
            out.writeUTF(sender);
            out.writeUTF(fileName);
            out.writeInt(fileData.length);
            out.write(fileData);
            out.flush();
        } catch (IOException e) {
            close("Error sending file: " + e.getMessage());
        }
    }
    
    public void grantControl() {
        try {
            hasControl = true;
            out.writeInt(Constants.MESSAGE_TYPE_CONTROL_GRANT);
            out.flush();
        } catch (IOException e) {
            close("Error granting control: " + e.getMessage());
        }
    }
    
    public void revokeControl() {
        try {
            hasControl = false;
            out.writeInt(Constants.MESSAGE_TYPE_CONTROL_REVOKE);
            out.flush();
        } catch (IOException e) {
            close("Error revoking control: " + e.getMessage());
        }
    }
    
    public void disconnect() {
        close("Disconnected by server");
    }
    
    public void sendMessage(Message message) {
        try {
            switch (message.getType()) {
                case Constants.MESSAGE_TYPE_CHAT:
                    sendChatMessage(message.getSender(), message.getContent());
                    break;
                case Constants.MESSAGE_TYPE_FILE:
                    sendFile(message.getSender(), message.getContent(), message.getData());
                    break;
                case Constants.MESSAGE_TYPE_CONTROL_GRANT:
                    grantControl();
                    break;
                case Constants.MESSAGE_TYPE_CONTROL_REVOKE:
                    revokeControl();
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            close("Error sending message: " + e.getMessage());
        }
    }
    
    public void close(String reason) {
        if (!isRunning) return;
        
        isRunning = false;
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Silent close
        }
        
        server.clientDisconnected(this);
    }
    
    public String getClientName() {
        return clientName;
    }
    
    public boolean hasControl() {
        return hasControl;
    }
}