package com.lowLevelDesign.FileSystem;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FileSystem fs = new FileSystem();
        // Create a scanner to handle user input
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true; // Flag to control the program loop
        // Display instructions for the user
        System.out.println("File System Manager - Commands:");
        System.out.println("1. create <path> - Create a new path");
        System.out.println("2. write <path> <content> - Write content to a file");
        System.out.println("3. read <path> - Read content from a file");
        System.out.println("4. delete <path> - Delete a path");
        System.out.println("5. display - Show the entire file system structure");
        System.out.println("6. exit - Exit the program");
        // Main program loop to process commands
        while (isRunning) {
            System.out.print("nEnter command: ");
            String input = scanner.nextLine().trim();// Read and trim user input
            String[] parts =
                    input.split("\\s+", 3); // Split input into command, path, and possibly content
            System.out.println("parts"+parts[0]);
            if (parts.length == 0)
                continue; // Skip empty input
            String command = parts[0].toLowerCase(); // Get the command
            try {
                switch (command) {
                    case "create":
                        // Create a new path
                        if (parts.length >= 2) {
                            String path = parts[1]; // Extract path
                            System.out.println("Creating a file at " + path);
                            boolean isCreated = fs.createPath(path); // Attempt to create the path
                            System.out.println(isCreated ? "Path created successfully" : "Failed to create path");
                        } else {
                            System.out.println("Usage: create <path>");
                        }
                        break;
                    case "write":
                        // Write content to a file
                        if (parts.length >= 3) {
                            String path = parts[1]; // Extract path
                            String content = parts[2]; // Extract content
                            boolean isWritten = fs.setFileContent(path, content); // Attempt to write content
                            System.out.println(
                                    isWritten ? "Content written successfully" : "Failed to write content");
                        } else {
                            System.out.println("Usage: write <path> <content>");
                        }
                        break;
                    case "read":
                        // Read content from a file
                        if (parts.length >= 2) {
                            String path = parts[1]; // Extract path
                            String content = fs.getFileContent(path); // Attempt to read content
                            if (content != null) {
                                System.out.println("Content: " + content);
                            } else {
                                System.out.println("Failed to read content");
                            }
                        } else {
                            System.out.println("Usage: read <path>");
                        }
                        break;
                    case "delete":
                        // Delete a specific path from the file system
                        if (parts.length >= 2) {
                            String path = parts[1]; // Extract path
                            boolean isDeleted = fs.deletePath(path); // Attempt to delete the path
                            System.out.println(isDeleted ? "Path deleted successfully" : "Failed to delete path");
                        } else {
                            System.out.println("Usage: delete <path>");
                        }
                        break;
                    case "display":
                        // Display the entire file system structure
                        System.out.println("nFile System Structure:");
                        fs.display();
                        break;
                    case "exit":
                        // Exit the program
                        isRunning = false;
                        System.out.println("Exiting...");
                        break;
                    default:
                        // Handle unknown commands
                        System.out.println(
                                "Unknown command. Available commands: create, write, read, delete, display, exit");
                }
            } catch (Exception e) {
                // Handle general exceptions
                System.out.println("Error: " + e.getMessage());
            }
        }
        // Close the scanner to release system resources
        scanner.close();
    }
}

/*------------------------------------------FileSystemNode-----------------------------------------*/

@Getter
abstract class FileSystemNode{
    String name;
    final Map<String , FileSystemNode> children= new HashMap<>();
    LocalDateTime createTime;
    LocalDateTime modifyTime;

    public FileSystemNode(String name){
        this.name = name;
        this.createTime = LocalDateTime.now();
        this.modifyTime = LocalDateTime.now();
    }

    public void addChild(String name,FileSystemNode child){
        children.put(name, child);
    }
    public FileSystemNode getChild(String childName){
        return children.get(childName);
    }
    public boolean hasChild(String childName){
        return children.containsKey(childName);
    }
    public int getChildCount(){
        return children.size();
    }
    public  void removeChild(String childName){
        children.remove(childName);
    }
    public  void setModifyTime(){
        this.modifyTime = LocalDateTime.now();
    }
    public abstract boolean isFile();
    public abstract void display(int level);

}

@Getter
@Setter
class File extends FileSystemNode{

    String content;
    String extension;
    public File(String name){
        super(name);
        this.content = "";
        this.extension = extractExtension(name);
    }
    public String extractExtension(String name){
        int dotIndex = name.lastIndexOf('.');
        return (dotIndex>0) ? name.substring(dotIndex+1):"";
    }
    @Override
    public boolean isFile() {
        return true;
    }

    @Override
    public void display(int level) {
        String indent =" ".repeat(level*2);
        System.out.println(indent+"🗂️"+getName());
    }
}

class Directory extends FileSystemNode{

    public Directory(String name){
        super(name);
    }

    @Override
    public boolean isFile() {
        return false;
    }

    @Override
    public void display(int level) {
        String indent =" ".repeat(level*2);
        System.out.println(indent+"📁"+getName()+"with size:"+getChildCount());

        for(FileSystemNode child:children.values()){
            child.display(level+1);
        }
    }
}

class FileSystem{
    FileSystemNode root;
    public FileSystem(){
        root = new Directory("/");
    }
    boolean isValidPath(String path){
        return path!=null && !path.isEmpty() && path.startsWith("/");
    }
    boolean createPath(String path){
        if(!isValidPath(path)){
            System.out.println("path creation Fialed - Invalid path: "+path);
            return false;
        }
        String[] split = path.split("/");
        FileSystemNode currentNode = root;
        for(int i=1;i<split.length-1;i++){
            if(split[i].isEmpty()){
                continue;
            }
            if(!currentNode.hasChild(split[i])){
                currentNode.addChild(split[i], new Directory(split[i]));
            }
            FileSystemNode node = currentNode.getChild(split[i]);
            if(node.isFile()){
                return  false;
            }
            currentNode = node;
        }
        if(split[split.length-1].isEmpty() || currentNode.hasChild((split[split.length-1]))){
            return false;
        }
        if(split[split.length-1].contains(".")){
            currentNode.addChild(split[split.length-1],new File(split[split.length-1]));
        }
        else{
            currentNode.addChild(split[split.length-1],new Directory(split[split.length-1]));
        }
        return true;
    }

    boolean deletePath(String path){
        if(!isValidPath(path)){
            return false;
        }
        String parentPath = getParentPath(path);
        FileSystemNode parentNode = getNode(parentPath);
        String currComponent = path.substring(path.lastIndexOf("/")+1);
        if(parentNode ==null || parentNode.isFile() || !parentNode.hasChild(currComponent)){
            return false;
        }
        parentNode.removeChild((currComponent));
        return true;
    }

    public void display() {
        root.display(0);
    }

    // Set content for file
    public boolean setFileContent(String path, String content) {
        FileSystemNode node = getNode(path);
        if (node == null || !node.isFile())
            return false;
        File file = (File) node;
        file.setContent(content);
        return true;
    }

    // Get content from file
    public String getFileContent(String path) {
        FileSystemNode node = getNode(path);
        if (node == null || !node.isFile())
            return null;
        File file = (File) node;
        return file.getContent();
    }

    private FileSystemNode getNode(String path){
        if(!isValidPath(path)){
            return null;
        }
        if(path.equals("/")){
            return root;
        }
        String [] pathComponents = path.split("/");
        FileSystemNode currentNode = root;
        for(int i=1;i<path.length();i++){
            if(pathComponents[i].isEmpty()){
                continue;
            }
            if(!currentNode.hasChild(pathComponents[i])){
                return null;
            }
            currentNode = currentNode.getChild(pathComponents[i]);
        }
        return currentNode;
    }

    private String getParentPath(String path){
        if(!isValidPath(path)){
            return null;
        }
        int lastSlash = path.lastIndexOf("/");
        if(lastSlash<=0){
            return "/";
        }
        return path.substring(0, lastSlash);
    }
}
