/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author tyson
 */

import java.io.Serializable;

public class Envelope implements Serializable {
    // add instance variables our envelope will need
    
    // Identify which version of the serializable class we want to use
    private static final long serialVersionUID = 1L;
    
    // Declare variables for ID, argument, and envelope contents
    private String id;
    private String argument;
    private Object contents;
    
    // Create a constructor for building envelopes
    public Envelope(String id, String arg, Object contents){
        this.id = id;
        this.argument = arg;
        this.contents = contents;
    }
    
    // Add getters and setters for all instance variables
    public String getId(){
        return id;
    }
    
    public void setId(String id){
        this.id = id;
    }
    
    public String getArg(){
        return argument;
    }
    
    public void setArg(String arg){
        this.argument = arg;
    }
    
    public Object getContents(){
        return contents;
    }
    
    public void setContents(Object contents){
        this.contents = contents;
    }
}
