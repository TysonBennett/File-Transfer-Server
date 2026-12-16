import java.io.IOException;
import java.util.ArrayList;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;

//import static ClientConsole.DEFAULT_PORT;

public class EchoServer extends AbstractServer 
{
  //Class variables *************************************************
  
  /**
   * The default port to listen on.
   */
  final public static int DEFAULT_PORT = 5555;
  
  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the echo server.
   *
   * @param port The port number to connect on.
   */
  public EchoServer(int port) 
  {
  	
        super(port);
  	
  	
  	try 
    {
      this.listen(); //Start listening for connections
    } 
    catch (Exception ex) 
    {
      System.out.println("ERROR - Could not listen for clients!");
    }
    
  
  }
  
   
  //Instance methods ************************************************
  
  /**
   * This method handles any messages received from the client.
   *
   * @param msg The message received from the client.
   * @param client The connection from which the message originated.
   */
  public void handleMessageFromClient(Object msg, ConnectionToClient client)
  {
      // First we will check to see if the message is an envelope
      if(msg instanceof Envelope){
          handleClientCommand((Envelope) msg, client);
      }
      else{
          // If its not an envelope, just handle regular client messages
          System.out.println("Message received: " + msg + " from " + client);
          
          // Get the sending client's username and room
          String username = (String) client.getInfo("username");
          String room = (String) client.getInfo("room");
          
          // Send the message to all clients in the same room as the sender
          sendToRoom(username + ": " + msg, room, client);
      }
  }
  
  // Add a method for sending messages only to a specific room
  public void sendToRoom(Object msg, String room, ConnectionToClient sender){
      // Create an array to threads for each client connection
      Thread[] clients = getClientConnections();
      
      // Loop through each connected client
      for(int i = 0; i < clients.length; i++){
          // Get the current client connection
          ConnectionToClient client = (ConnectionToClient) clients[i];
          
          // if the client is not null, is not the sender, and is in the same room as the sender
          if(client != null && client != sender && room.equals(client.getInfo("room"))){
              // Try sending the message to the client
              try{
                  client.sendToClient(msg);
              }
              catch(IOException ioe){
                  // Notify the server if the message fails to send
                  System.out.println("Failed to send message to client.");
              }
          }
      }
  }
  
  // Add a method for sending private messages to a specified user
  public void sendPrivateMessage(String username, Object msg, ConnectionToClient sender){
      // Create an array to threads for each client connection
      Thread[] clients = getClientConnections();
      
      // Loop through the list of clients to find the desired recipient
      for(int i = 0; i < clients.length; i++){
          ConnectionToClient client = (ConnectionToClient) clients[i];
          
          // If the current client is the desired recipient
          if(client != null && username.equals(client.getInfo("username"))){
              // Try sending the private message
              try{
                  client.sendToClient("[PM] " + sender.getInfo("username") + ": " + msg);
              }
              catch(IOException ioe){
                  System.out.println("Failed to send private message.");
              }
              
              // Break out of the loop if the recipient is found
              return;
          }
      }
      
      // Notify the sender if the recipient could not be found
      try{
          sender.sendToClient("User not found: " + username);
      }
      catch(IOException ioe){
          System.out.println("Failed to notify sender.");
      }
  }
  
  // Add a method for retrieving a list of users in the local chatroom
  public ArrayList<String> getLocalUsers(String room){
      // Create an arraylist for holding local usernames
      ArrayList<String> users = new ArrayList<>();
      
      // Get all client connections
      Thread[] clients = getClientConnections();
      
      // Loop through client connections
      for(int i = 0; i < clients.length; i++){
          // Get the current client connection
          ConnectionToClient client = (ConnectionToClient) clients[i];
          
          // Check if the client is in the same room as the requestor
          if(client != null && room.equals(client.getInfo("room"))){
              // add them to the list of users
              users.add((String) client.getInfo("username"));
          }
      }
      
      return users;
  }
  
  // Method for retrieving all active chatrooms and their user counts
  public HashMap<String, Integer> getActiveRooms(){
      // Create a hashmap to store the name of all active chatrooms and their user counts
      HashMap<String, Integer> activeRooms = new HashMap();
      
      // Get all the currently connected clients
      Thread[] clients = getClientConnections();
      
      // Loop through all the connected clients
      for(int i = 0; i < clients.length; i++){
          // Get the current client connection
          ConnectionToClient client = (ConnectionToClient) clients[i];
          
          // If the client exists
          if(client != null){
              // Get their current chatroom
              String room = (String) client.getInfo("room");
              
              // If the client's room attribute is not null
              if(room != null){
                  // Increment the number of users in the current user's chatroom
                  activeRooms.put(room, activeRooms.getOrDefault(room, 0) + 1);
              }
          }
      }
      
      // Return the hashmap of rooms and occupancy
      return activeRooms;
  }
  
  // Method for saving files uploaded to the server into a folder called uploads
  public void saveUploadedFiles(Envelope envelope, ConnectionToClient client){
      // Get the file name and contents from the envelope
      String fileName = envelope.getArg();
      byte[] fileContents = (byte[]) envelope.getContents();
      
      // Attempt to save the file to the uploads directory
      try{
          // Create the uploads directory if it doesn't exist yet
          File uploadDirectory = new File("uploads");
          Files.createDirectories(uploadDirectory.toPath());
          
          // Make reference to the destination the new file will be stored in
          File uploadedFile = new File(uploadDirectory, new File(fileName).getName());
          
          // Write the file contents into the destination file
          Files.write(uploadedFile.toPath(), fileContents);
          
          // Write confirmation of file storage to the server
          System.out.println("File uploaded: " + uploadedFile.getName());
          
          // Send confirmation of file storage to the client
          client.sendToClient("File successfully uploaded: " + uploadedFile.getName());
      }
      catch(IOException ioe){
          // Print a notification of failed upload to the server
          System.out.println("Failed to save uploaded file.");
          
          // Attempt to notify the client that we failed to save their file
          try{
              client.sendToClient("Failed to upload file to the server.");
          }
          catch(IOException ioex){
              System.out.println("Failed to notify client of file upload failure.");
          }
      }
  }
  
  // Method for retrieving the list of files uploaded to the server
  public ArrayList<String> getUploadedFiles(){
      // Instantiate an arraylist to store the names of the files on the server
      ArrayList<String> fileNames = new ArrayList<>();
      
      // Create a reference to the uploads directory so we know where to look for files
      File uploadDirectory = new File("uploads");
      
      // Get an array of all the files from the uploads directory
      File[] files = uploadDirectory.listFiles();
      
      // Check to see if the directory exists before we try to operate on it
      if(files != null){
          // For each file stored in the directory
          for(File file : files){
              // If the file is actually a file and not a subdirectory
              if(file.isFile()){
                  // Add the file to the list of file names we want to return
                  fileNames.add(file.getName());
              }
          }
      }
      
      // Return the list of file names
      return fileNames;
  }
  
  // Method for sending requested files to the client
  public void sendRequestedFile(String fileName, ConnectionToClient client){
      try{
          // Get the requested file from the uploads directory
          File uploadDirectory = new File("uploads");
          File requestedFile = new File(uploadDirectory, new File(fileName).getName());
          
          // Make sure the requested file actually exists in the directory
          if(!requestedFile.exists() || !requestedFile.isFile()){
              client.sendToClient("File could not be found: " + fileName);
              return;
          }
          
          // Convert the requested file into an array of bytes
          byte[] fileContents = Files.readAllBytes(requestedFile.toPath());
          
          // Create an envelope with the file and file name
          Envelope response = new Envelope("#ftpGet", requestedFile.getName(), fileContents);
          
          // Send the requested file to the client
          client.sendToClient(response);
          
          // Print success notification to the server
          System.out.println("Successfully sent file to the client");
      }
      catch(IOException ioe){
          // Print a notification of failed upload to the server
          System.out.println("Failed to send the file to the client.");
          
          // Attempt to notify the client that we failed to save their file
          try{
              client.sendToClient("Failed to retrieve the file from the server.");
          }
          catch(IOException ioex){
              System.out.println("Failed to notify the client of file sending failure.");
          }
      }
  }
  
  // Add a method for handling envelopes from the client
  public void handleClientCommand(Envelope envelope, ConnectionToClient client){
      // For now just print out envelope id
      System.out.println("Command received: " + envelope.getId());
      
      // If the envelope id is the setName keyphrase
      if(envelope.getId().equals("setName")){
          // Set the client username to the provided argument
          client.setInfo("username", envelope.getArg());
          
          // Send updated username to the client
          sendClientInfo(client);
          
          // Print a notification that the username was set
          System.out.println("Client username set to: " + client.getInfo("username"));
      }
      
      // If the envelope id is the join keyphrase
      if(envelope.getId().equals("join")){
          // Hold the room the client wants to connect to
          String room = envelope.getArg();
          
          // Update the client's room to the requested room
          client.setInfo("room", room);
          
          // send info to client
          sendClientInfo(client);
          
          // display the user's new room on the server side
          System.out.println(client.getInfo("username") + " has joined " + room);
          
          // Attempt to notify the client
          try{
              client.sendToClient("You have joined the " + room + " chatroom.");
          }
          catch(IOException ioe){
              System.out.println("Failed tto notify the client.");
          }
      }
      
      // If the envelope ID is the PM keyphrase,  send a private message
      if(envelope.getId().equals("pm")){
          sendPrivateMessage(envelope.getArg(), envelope.getContents(), client);
      }
      
      // If the envelope ID is the yell keyphrase, send the message to all clients
      if(envelope.getId().equals("yell")){
          // Get the sender username
          String username = (String) client.getInfo("username");
          
          // Send the message to all clients
          sendToAllClients("[Yell] " + username + ": " + envelope.getContents());
      }
      
      // If the envelope ID is the who keyphrase, get the list of users in the room
      if(envelope.getId().equals("who")){
          // Get the requestor's current room
          String room = (String) client.getInfo("room");
          
          // Get the list of all users in that room
          ArrayList<String> users = getLocalUsers(room);
          
          // Create an envelope containing the list of users
          Envelope response = new Envelope("who", null, users);
          
          // Try sending that envelope to the requestor
          try{
              client.sendToClient(response);
          }
          catch(IOException ioe){
              System.out.println("Failed to send user list to requestor.");
          }
      }
      
      // Handle files sent to the server using the ftp upload keyphrase
      if(envelope.getId().equals("#ftpUpload")){
          // Save the uploaded file to the server
          saveUploadedFiles(envelope, client);
      }
      
      // Handle requests from the client to list all available files
      if(envelope.getId().equals("#ftpList")){
          // Get the list of files uploaded to the uploads directory
          ArrayList<String> fileNames = getUploadedFiles();
          
          // Create an envelope containing all the file names
          Envelope response = new Envelope("#ftpList", null, fileNames);
          
          // Try sending the response envelope back to the client
          try{
              client.sendToClient(response);
          }
          // If it fails, throw an exception message to the server
          catch(IOException ioe){
              System.out.println("Failed to send the file list to the client.");
          }
      }
      
      // Handle requests from the client to send a file they want to download
      if(envelope.getId().equals("#ftpGet")){
          sendRequestedFile(envelope.getArg(), client);
      }
      
      // Handle requests for the list of active chatrooms
      if(envelope.getId().equals("rooms")){
          // Get the active rooms and their user counts
          HashMap<String, Integer> activeRooms = getActiveRooms();
          
          // Create an envelope containing the active rooms
          Envelope response = new Envelope("rooms", null, activeRooms);
          
          // Try sending the room list to the client
          try{
              client.sendToClient(response);
          }
          catch(IOException ioe){
              System.out.println("Failed to send active room list to the client.");
          }
      }
  }
  
  // Method for sending a client their current username and chatroom
  private void sendClientInfo(ConnectionToClient client){
      // Get the client's current info
      String username = (String) client.getInfo("username");
      String room = (String) client.getInfo("room");
      
      // Try sending the info to the client
      try{
          // Create and send an envelope with the client info
          Envelope envelope = new Envelope("clientInfo", username, room);
          client.sendToClient(envelope);
      }
      catch(IOException ioe){
              System.out.println("Failed to send info to client.");
      }
  }
    
  /**
   * This method overrides the one in the superclass.  Called
   * when the server starts listening for connections.
   */
  protected void serverStarted()
  {
    System.out.println
      ("Server listening for connections on port " + getPort());
  }
  
  /**
   * This method overrides the one in the superclass.  Called
   * when the server stops listening for connections.
   */
  protected void serverStopped()
  {
    System.out.println
      ("Server has stopped listening for connections.");
  }
  
  //Class methods ***************************************************
  
  /**
   * This method is responsible for the creation of 
   * the server instance (there is no UI in this phase).
   *
   * @param args[0] The port number to listen on.  Defaults to 5555 
   *          if no argument is entered.
   */
  public static void main(String[] args)
  {
      // Set the port as the default port
    int port = DEFAULT_PORT; // Port to listen on
    
    try
    {
      port = Integer.parseInt(args[0]);
    }
    catch(ArrayIndexOutOfBoundsException e)
    {
      // If we don't find a port, keep it as the default port
    }
    catch(NumberFormatException nfe)
    {
        // If the port number is invalid, use the default port
        System.out.println("Port Number Invalid. Using Default Port.");
    }
	
    EchoServer sv = new EchoServer(port);
    
    
    try 
    {
      sv.listen(); //Start listening for connections
    } 
    catch (Exception ex) 
    {
      System.out.println("ERROR - Could not listen for clients!");
    }
    
  }

  
  
  
  protected void clientConnected(ConnectionToClient client) {
      // When the client connects, assign them a default username
      client.setInfo("username", "user" + client.threadId());
      
      // Send the client to the default chatroom, commons
      client.setInfo("room", "commons");
      
      // send info to client
      sendClientInfo(client);
      
      // Print out notification of client connection
      System.out.println("<Client Connected:"+client+">");
      
      // Print out basic info about the new client connection
      System.out.println(client.getInfo("username") + " has joined " + client.getInfo("room"));
      
      // Try sending a message to the client to notify them they are in the common room
      try{
          client.sendToClient("You have joined the common room.");
      }
      catch(IOException ioe){
          System.out.println("Failed to notify client of chatroom assignment.");
      }
  }
  
  // Override the abstract server method for handling client disconnections
  // We will use this to print a line on the server side to notify of client disconnection
  @Override
  protected synchronized void clientDisconnected(ConnectionToClient client){
      System.out.println("<Client Disconnected>");
  }
  
  // Additionally we want to handle what happens if we encounter a communication exception
  // This could include if the client closes the connection on their end
  // We will override the method that does this to throw a disconnection message
  @Override
  protected synchronized void clientException(ConnectionToClient client, Throwable exception){
      System.out.println("<Client Disconnected>");
  }

  
}
//End of EchoServer class
