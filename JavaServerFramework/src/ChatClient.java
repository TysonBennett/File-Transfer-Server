import java.util.ArrayList;
import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/**
 * This class overrides some of the methods defined in the abstract
 * superclass in order to give more functionality to the client.
 */
public class ChatClient extends AbstractClient
{
  //Instance variables **********************************************
  
  /**
   * The interface type variable.  It allows the implementation of 
   * the display method in the client.
   */
  ChatIF clientUI; 

  
  //Constructors ****************************************************
  
  /**
   * Constructs an instance of the chat client.
   *
   * @param host The server to connect to.
   * @param port The port number to connect on.
   * @param clientUI The interface type variable.
   */
  
  public ChatClient(String host, int port, ChatIF clientUI) 
    throws IOException 
  {
    super(host, port); //Call the superclass constructor
    this.clientUI = clientUI;
    openConnection();
  }

  
  //Instance methods ************************************************
    
  /**
   * This method handles all data that comes in from the server.
   *
   * @param msg The message from the server.
   */
  @Override
  public void handleMessageFromServer(Object msg) 
  {
      // If the message is an envelope
      if(msg instanceof Envelope){
          handleServerCommand((Envelope) msg);
      }
      else{
          // Display regular chat messages to the client UI
          clientUI.display(msg.toString());
      }
  }
  
  // Add a method for handling commands from the server (envelope commands)
  public void handleServerCommand(Envelope envelope){
      // If the envelope ID is who
      if(envelope.getId().equals("who")){
          // Get the list of users from the envelope
          ArrayList<String> users = (ArrayList<String>) envelope.getContents();
          
          // Print a header for the list of users
          clientUI.display("Users in the current room: ");
          
          // Print out the list of users
          for(String username : users){
              clientUI.display(username);
          }
      }
      
      // If the command from the server is the ftpList command
      if(envelope.getId().equals("#ftpList")){
          // Get the list of file names from the envelope
          ArrayList<String> fileNames = (ArrayList<String>) envelope.getContents();
          
          // update the list on the UI
          if(clientUI instanceof GUIConsole){
            ((GUIConsole) clientUI).updateFileList(fileNames);
            return;
          }
          
          // If there are no files in the uploads directory
          if(fileNames.isEmpty()){
              // Tell the client no files were found on the server
              clientUI.display("No files were found on the server.");
          }
          // If we did find files on the server
          else{
              clientUI.display("Available files:");
              
              // Print out each file in the list
              for(String fileName: fileNames){
                  clientUI.display(fileName);
              }
          }
      }
      
      // If the command from the server is the ftpGet command
      if(envelope.getId().equals("#ftpGet")){
          saveDownloadedFile(envelope);
      }
      
      // Handle the list of active chatrooms from the server
      if(envelope.getId().equals("rooms")){
          // Extract the hashmap from the envelope
          HashMap<String, Integer> activeRooms = (HashMap<String, Integer>) envelope.getContents();
          
          // Update the active chatroom list in the GUI
          if(clientUI instanceof GUIConsole){
              ((GUIConsole) clientUI).updateActiveRooms(activeRooms);
          }
          else{
              // display the list if we are using the console
              clientUI.display("Active chatrooms:");
          
              // Loop through each room and display it with its user count
              for(Map.Entry<String, Integer> room: activeRooms.entrySet()){
                    clientUI.display(room.getKey() + " (" + room.getValue() + " users)");
              }
          }
          
          return;
      }
      
      // Handle updated client info
      if(envelope.getId().equals("clientInfo")){
          // Get the username and room from the envelope
          String username = envelope.getArg();
          String room = (String) envelope.getContents();
          
          // Update UI elements with the new info
          if(clientUI instanceof GUIConsole){
              ((GUIConsole) clientUI).updateClientInfo(username, room);
          }
      }
      
      //clientUI.display("Command received: " + envelope.getId());
  }

  /**
   * This method handles all data coming from the UI            
   *
   * @param message The message from the UI.    
   */
  public void handleMessageFromClientUI(String message)
  {
    
      if(message.charAt(0)=='#'){
      	
      	handleClientCommand(message);
      	
      }	
      else{
    try
    {		
      sendToServer(message);
    }
    catch(IOException e)
    {
      clientUI.display
        ("Could not send message to server.  Terminating client.......");
      quit();
    }
    }
  }
  
  /**
   * This method terminates the client.
   */
  public void quit()
  {
    try
    {
      closeConnection();
    }
    catch(IOException e) {}
    System.exit(0);
  }
  
  public void connectionClosed() {
  	
  		System.out.println("Connection closed");
  	
  	}
  
  // Override the abstract client method called when a connection error occurs
  // We will simply print a message to the client to notify them of failure
  @Override
  protected void connectionException(Exception e)
  {
      clientUI.display("Connection to the server has been lost.");
  }
  		
  		
  public void handleClientCommand(String message){
            
    if(message.equals("#quit")){
        clientUI.display("Shutting Down Client");
        quit();
    }
      	
    if(message.equals("#logoff")){
        clientUI.display("Disconnecting from server");
      	try
    	{
            closeConnection();
    	}
    	catch(IOException e) {};
    }
      	
    if(message.indexOf("#setHost")>0){
      		
        if(isConnected())
            clientUI.display("Cannot change host while connected");
        else
            setHost( message.substring(8, message.length()) );
    }
      	
    if(message.indexOf("#setPort")>0){
      		
      	if(isConnected())
            clientUI.display("Cannot change port while connected");
      	else
            setPort( Integer.parseInt(message.substring(8, message.length()) ));
    }
      	
    if(message.equals("#login")){
      		
        if(isConnected())
            clientUI.display("already connected");
        else{
      		
            try{	
      		openConnection();
            }
            catch(IOException e)
            {
                clientUI.display("failed to connect to server.");
            }
        }
    }
            
    // If the message starts with the join room keyphrase
    if(message.startsWith("#join ")){
        // Create an instance variable to hold the desired chatroom
        String room  = message.substring(6).trim();
                
        // If the room name is empty, as the user to try again with a room name
        if(room.isEmpty()){
            clientUI.display("Please try again, including a room name.");
            return;
        }
                
        // Call the method for joining a chatroom
        joinRoom(room);
    }
            
    // If the message starts with the set name keyphrase
    if(message.startsWith("#setName ")){
        // Create an instance variable to hold the client username
        String username = message.substring(9).trim();
        
        // Check to see if the username is valid
        if(username.isEmpty() || username.matches(".*\\+.*")){
            clientUI.display("Please enter a username without spaces.");
            return;
        }
        
        // Call the method to change the client username
        changeUsername(username);
    }
            
    // Handle client commands to send private messages
    if(message.startsWith("#pm ")){
        // Split the message into the 3 envelope parts
        String[] parts = message.split(" ", 3);

        // If the message doesn't fit the format, print instructions for PM usage
        if(parts.length < 3 || parts[1].isEmpty() || parts[2].trim().isEmpty()){
            clientUI.display("PM command usage: #pm <username> <message>");
            return;
        }

        // Get the username and message the client wants to send
        String username = parts[1];
        String privateMessage = parts[2];

        sendPrivateMessage(username, privateMessage);
    }

    // Handle client commands to send yell messages
    if(message.startsWith("#yell ")){
        // Get the message the sender wants to send
        String yellMessage = message.substring(6).trim();

        // If the message doesn't fit the format, print instructions for yell usage
        if(yellMessage.isEmpty()){
            clientUI.display("Yell Usage: #yell <message>");
            return;
        }

        // Call the send yell method
        sendYell(yellMessage);
    }

    // Handle client who command usage
    if(message.equals("#who")){
        // Call the method for requesting local users
        requestLocalUsers();
    }
    
    // Handle client requests for the list of files in the uploads directory
    if(message.startsWith("#ftpList")){
        // Call the method to request the list from the server
        requestFileList();
    }
    
    // Handle client requests to download a specified file
    if(message.startsWith("#ftpGet")){
        // Get the file file name from the request
        String fileName = message.substring(7).trim();
        
        // If there is no filename, notify the client they need to provide one
        if(fileName.isEmpty()){
            clientUI.display("Please provide a file name.");
            return;
        }
        
        // Send the request to the server
        requestFileDownload(fileName);
    }
    
    if(message.equals("#rooms")){
        requestActiveRooms();
    }
  		
  }
  
    // Method for uploading files to the server
    public void uploadFile(File fileToUpload){
        // Attempt to upload the file to the server using an envelope
        try{
            // Read the file's contents into a byte array
            byte[] fileContents = Files.readAllBytes(fileToUpload.toPath());
            
            // Creata an envelope containing the file
            Envelope envelope = new Envelope(
                "#ftpUpload",
                fileToUpload.getName(),
                fileContents
            );
            
            // Send the envelope to the server
            sendToServer(envelope);
            
            // Display a message to the client that they uploaded the file successfully
            clientUI.display("File sent: " + fileToUpload.getName());
        }
        catch(IOException ioe){
            clientUI.display("Failed to upload file to the server");
        }
    }
    
    // Method for requesting a list of the files available in the uploads directory on the server
    public void requestFileList(){
        // Attempt to send a request for the server to return the list of files in the uploads directory
        try{
            Envelope envelope = new Envelope("#ftpList", null, null);
            sendToServer(envelope);
        }
        // If we fail, throw an exception message to the client
        catch(IOException ioe){
            clientUI.display("Failed to request the file list from the server.");
        }
    }
    
    // Method for allowing the user to request a file download off the server
    public void requestFileDownload(String fileName){
        // Try requesting the download of a specific file from the server
        try{
            // Create an envelope requesting the requested file, and send it to the server
            Envelope envelope = new Envelope("#ftpGet", fileName, null);
            sendToServer(envelope);
        }
        // If we run into any hangups, throw an exception to the user
        catch(IOException ioe){
            clientUI.display("Failed to request the file from the server.");
        }
    }
    
    // Method for requesting a list of active chatrooms
    public void requestActiveRooms(){
        // Try creating and sending an envelope with the request for active chatrooms
        try{
            Envelope envelope = new Envelope("rooms", null, null);
            sendToServer(envelope);
        }
        // If we fail throw an error message
        catch(IOException ioe){
            clientUI.display("Failed to request active chatrooms.");
        }
    }
    
    // Method for sending a yell message to all users
    public void sendYell(String message){
        // Try sending a yell command to the server
        try{
            Envelope envelope = new Envelope("yell", null, message);
            sendToServer(envelope);
        }
        catch(IOException ioe){
            clientUI.display("Failed to send yell message.");
        }
    }
    
    // Method for sending a private message to a specific user
    public void sendPrivateMessage(String username, String message){
        // Try creating an envelope with the message and sending it to the server
        try{
            Envelope envelope = new Envelope("pm", username, message);
            sendToServer(envelope);
        }
        catch(IOException ioe){
            clientUI.display("Failed to send private message.");
        }
    }
    
    // Method for requesting the users in the current chatroom
    public void requestLocalUsers(){
        // Try creating an envelope with the command to return local users
        try{
            Envelope envelope = new Envelope("who", null, null);
            sendToServer(envelope);
        }
        catch(IOException ioe){
            clientUI.display("Failed to request user list from the server.");
        }
    }
    
    // Method for changing the client's username
    public void changeUsername(String username){
        // Try creating an envelope with the command to change the client username
        try{
            Envelope envelope = new Envelope("setName", username, null);
            sendToServer(envelope);
        }
        catch(IOException ioe){
            clientUI.display("Failed to send username change request to the server.");
        }
    }
    
    // Method for joining or creating a chatroom
    public void joinRoom(String room){
        // Try creating an envelope with the command to change chatrooms
        try{
            Envelope envelope = new Envelope("join", room, null);
            sendToServer(envelope);
        }
        catch(IOException ioe){
            clientUI.display("Failed to join requested chatroom.");
        }
    }
    
    // Method for downloading files from the server
    public void saveDownloadedFile(Envelope envelope){
        // Get the file name and contents from the envelope
        String fileName = envelope.getArg();
        byte[] fileContents = (byte[]) envelope.getContents();
        
        // Try saving the file
        try{
            // Create the downloads directory if it doesn't exist
            File downloadDirectory = new File("downloads");
            Files.createDirectories(downloadDirectory.toPath());
            
            // Create a reference to the download destination
            File downloadedFile = new File(downloadDirectory, new File(fileName).getName());
            
            // Write file contents to the new file location
            Files.write(downloadedFile.toPath(), fileContents);
            
            // Notify the client that the file was downloaded successfully
            clientUI.display("File successfully downloaded: " + downloadedFile.getName());
        }
        // Id we fail, send a failure notification to the client
        catch(IOException ioe){
            clientUI.display("Failed to download file from the server.");
        }
    }
}
//End of ChatClient class
