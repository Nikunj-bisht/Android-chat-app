package com.example.composelearning.dtos;


import com.example.composelearning.MessageTypes;

 public class Message {
     String message;
     String id;
     boolean liked = false;
     private Integer userCount;
     String reactionCode;
     private MessageTypes actionType; // react or message


     private String userName;
     public String getUserName() {
         return userName;
     }

     public void setUserName(String userName) {
         this.userName = userName;
     }

     public Integer getUserCount() {
         return userCount;
     }

     public void setUserCount(Integer userCount) {
         this.userCount = userCount;
     }

     public String getReactionCode() {
         return reactionCode;
     }

     public void setReactionCode(String reactionCode) {
         this.reactionCode = reactionCode;
     }



    public MessageTypes getActionType() {
        return actionType;
    }

    public void setActionType(MessageTypes actionType) {
        this.actionType = actionType;
    }
    public Message(){

    }
    public Message(String message){
        this.message = message;
    }
    public Message(String message,MessageTypes type,String name){
        this.message = message;
        this.actionType = type;
        this.userName = name;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean getLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }
}
