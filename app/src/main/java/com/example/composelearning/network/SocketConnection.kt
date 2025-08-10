package com.example.composelearning.network

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.composelearning.MessageTypes
import com.example.composelearning.dtos.Message
import com.google.gson.Gson
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent

object SocketManager{

    private val stompClient = Stomp.over(
        Stomp.ConnectionProvider.OKHTTP,
        "ws://192.168.1.91:8080/ws"
    )
    @SuppressLint("CheckResult")
    fun connect(onConnect:()->Unit,onDisconnect:()->Unit){
        if(!stompClient.isConnected){
            stompClient.connect()
            stompClient.lifecycle().subscribe{
                if(it.type == LifecycleEvent.Type.OPENED){
                    it?.message?.toString()?.let { it1 -> Log.e("connected to server", it1) };
                    onConnect();
                }else if(it.type == LifecycleEvent.Type.ERROR){
                    Log.e("errorrr->>>",it?.exception.toString());
                }else if(it.type == LifecycleEvent.Type.CLOSED){
                    it?.exception?.toString()?.let { it1 -> Log.e("disconnected to server", it1) };
//                    onDisconnect();
                }
            }
        }
    }
    fun disConnect(){
        stompClient.disconnect();
    }
    @SuppressLint("CheckResult")
    fun subscribe(topic:String, onMessage:(Message)->Unit){
        Log.e("conn-->>>","Connected to "+topic)
        stompClient.topic(topic).doOnSubscribe({
            Log.e("Subbb-->>>","Connected to ")
            Handler(Looper.getMainLooper()).postDelayed({
                stompClient.send("/app/chat.addUser","{}").subscribe({
                    // Success
                    Log.d("Subbb-->>>3", "Message sent successfully")
                },
                    { error ->
                        // Error handling
                        Log.e("Subbb-->>>4", "Error sending message: ${error.message}", error)
                    })
            }, 1000) // 2 seconds delay

        }).subscribe{
            val json = Gson().fromJson(it.payload,Message::class.java);
            Log.e("conn-->>>","Connected to "+it.payload)

            onMessage(json)
        }
    }
    @SuppressLint("CheckResult")
    fun subscribeToUserCount(topic:String, updateUsers:(Int)->Unit){
        stompClient.topic(topic).subscribe{
            updateUsers(it.payload.toInt());
        }
    }
    fun  isConnected():Boolean{
        return stompClient.isConnected;
    }
    @SuppressLint("CheckResult")
    fun sendMessage(topic:String, message: Message){
        val mssg = Gson().toJson(message);
        Log.e("conn-->>>2",mssg)
        stompClient.send(topic,mssg).subscribe({
            // Success
            Log.d("conn-->>>", "Message sent successfully")
        },
            { error ->
                // Error handling
                Log.e("conn-->>>error", "Error sending message: ${error.message}", error)
            })
    }

}