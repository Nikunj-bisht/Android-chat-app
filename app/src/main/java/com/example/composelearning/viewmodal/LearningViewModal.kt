package com.example.composelearning.viewmodal

import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.MessageTypes
import com.example.composelearning.codeUtil.DataManager
import com.example.composelearning.dtos.Message
import com.example.composelearning.network.SocketManager
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LearningViewModal(application: Application) : AndroidViewModel(application) {
    val textFieldValue = MutableLiveData("");
    val nameListValues = MutableLiveData<MutableList<Message>>();
    val connected = MutableLiveData<Boolean>( false);
    val showBottomsheet = MutableLiveData<Boolean>(false);
    val currentSelectedMssg = MutableLiveData<Message>(null);
    val userCount = MutableLiveData<Int>(0);
    val name = MutableLiveData("");

    init {
        if(!SocketManager.isConnected()){
            SocketManager.connect(onConnect = {

                    viewModelScope.launch (Dispatchers.Main){
                        connected.value = true
                    }
                    connect()

            }, onDisconnect = {

            })
          val dataStore = DataManager(application.applicationContext);
            name.value = dataStore.getData("name");
        }
    }
    fun setTextFieldValue(value:String){
        textFieldValue.value = value;
    }
    fun setUserName(){

    }
    fun openSheet(sel:Boolean){
        Log.d("Bottom1", "List updated:}")

        viewModelScope.launch (Dispatchers.Main){
            showBottomsheet.value = sel
        }
    }
    fun currentSelected(mssg:Message){
        currentSelectedMssg.value = mssg;
    }
    fun setNameListValues(name:Message){
        Log.d("ViewModel1", "List updated:${Gson().toJson(name)}")

        if(name.actionType == MessageTypes.JOIN){
            viewModelScope.launch(Dispatchers.Main) {
                userCount.value = name.userCount;
            }
            return;
        }
        viewModelScope.launch(Dispatchers.Main) {
            val currentList = nameListValues.value ?: mutableListOf()
            if(name.actionType == MessageTypes.CHAT){
                val updatedList = currentList.toMutableList() // create a NEW list
                updatedList.add(name)
                nameListValues.value = updatedList
            }
            else if (name.actionType == MessageTypes.REACT){
                val updatedList = currentList.map { mssg ->
                    if (name.id == mssg.id) {
                        Message().apply {
                            this.id = mssg.id
                            this.message = mssg.message
                            this.actionType = mssg.actionType
                            this.liked = name.liked // updated
                            this.reactionCode = name.reactionCode
                            this.userName = name.userName
                        }
                    } else {
                        mssg
                    }}
                Log.d("ViewModel", "List updated:${Gson().toJson(updatedList)} ${Gson().toJson(name)}")

                nameListValues.value = updatedList.toMutableList()
            }
        }

    }
    fun connect(){
       SocketManager.subscribe("/room"){
             message -> setNameListValues(message)
       }
    }
    fun disconnect(){

    }
    fun sendMessage(message:String){
         Log.e("conn-->>>1",message)
        SocketManager.sendMessage("/app/chat.sendMessage", Message(message,MessageTypes.CHAT,name.value))
    }
    fun sendReaction(message: Message){
        val tempMssg = Message();
        tempMssg.message = message.message;
        tempMssg.id = message.id;
        tempMssg.actionType = MessageTypes.REACT;
        tempMssg.reactionCode = message.reactionCode
        tempMssg.userName = message.userName
        Log.e("link-->>>1", Gson().toJson(tempMssg))
        SocketManager.sendMessage("/app/chat.sendMessage",tempMssg);
    }
}