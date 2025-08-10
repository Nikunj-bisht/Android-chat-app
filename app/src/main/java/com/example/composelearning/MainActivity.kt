package com.example.composelearning

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.emoji2.emojipicker.EmojiPickerView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import com.example.composelearning.codeUtil.DataManager
import com.example.composelearning.dtos.Message
import com.example.composelearning.screens.DetailScreen
import com.example.composelearning.ui.theme.ComposeLearningTheme
import com.example.composelearning.ui.theme.Purple40
import com.example.composelearning.viewmodal.LearningViewModal

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            Greeting()
            NavigationSetup()
}

    }
}

fun hello(val1:String,val2:String?=null){

}
@Composable
fun RenderText(){

}
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SuspiciousIndentation", "UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Greeting(viewModal:LearningViewModal = viewModel(), navController: NavHostController?) {
    val items by viewModal.nameListValues.observeAsState(initial = emptyList());
    val connected = viewModal.connected.observeAsState();
    val showBottomsheet = viewModal.showBottomsheet.observeAsState();
    val currentSelectedMssg  = viewModal.currentSelectedMssg.observeAsState();
    val onlineUsers = viewModal.userCount.observeAsState();
    val userName = viewModal.name.value;
    if(connected.value == true){
        Toast.makeText(LocalContext.current,"Connected",Toast.LENGTH_LONG).show()
    }
    if(showBottomsheet.value == true){
        ModalBottomSheet(
            onDismissRequest = {  viewModal.openSheet(false) },
            sheetState = rememberModalBottomSheetState()
        ) {
            // Your bottom sheet content goes here
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { context ->
                    EmojiPickerView(context).apply {
                        // Optional: Customize grid columns
                        emojiGridColumns = 9
                        // Set a listener to handle emoji selection
                        setOnEmojiPickedListener { emojiViewItem ->
                            Log.e("conn-->>>23",emojiViewItem.emoji)
                            val tempMssg = Message();
                            tempMssg.message = currentSelectedMssg.value?.message
                            tempMssg.reactionCode = emojiViewItem.emoji;
                            tempMssg.id = currentSelectedMssg.value?.id;
                            tempMssg.liked = currentSelectedMssg.value?.liked ?: false;
                            tempMssg.actionType = MessageTypes.REACT;
                            tempMssg.userName = currentSelectedMssg.value?.userName;
                            currentSelectedMssg.value?.let { viewModal.sendReaction(
                                tempMssg
                            ) }
                            viewModal.openSheet(false)
//                            showBottomsheet.value = false;

                        }
                    }
                }
            )
        }
    }
    Scaffold(topBar = { connected.value?.let { onlineUsers.value?.let { it1 -> TopBar(it, it1) } } }, bottomBar = { SendMessageView(onButtonClick = { value ->
        viewModal.sendMessage(value)
    })}, modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
            innerPadding ->
    LazyColumn (
        modifier = Modifier
            .wrapContentWidth().fillMaxSize().padding(innerPadding).background(Color.White)
    ) {
            items(items) { name ->
                if (userName != null) {
                    CustomeSurface(name, onClick = { arg ->
                        viewModal.sendReaction(arg)
                    }, onLongPress = { arg ->
                        viewModal.currentSelected(arg)
                        viewModal.openSheet(true)
                    },userName)
                }
            } } } }

@Composable
fun SendMessageView(onButtonClick:(value:String)->Unit){
    val message = remember { mutableStateOf("") }
    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
        OutlinedTextField(value = message.value, onValueChange =  {value->message.value = value}, label = { Text(text = "Message") },        modifier = Modifier.weight(4f)
        )

            IconButton( onClick = { onButtonClick(message.value) },modifier = Modifier.weight(1f)) {
                                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Liked",
                            tint = Purple40,
                            modifier = Modifier.size(30.dp)
                        )
            }
        }

}



@Composable
fun NavigationSetup(){
    val navController = rememberNavController();
    val context = LocalContext.current
    val dataStore = remember { DataManager(context) }
    NavHost(navController = navController, startDestination = if(dataStore.getData("name")==null || dataStore.getData("name") == "") "detail" else "chat"){
        composable("chat") {
            Greeting(navController = navController);
        }
        composable("detail") {
           DetailScreen(onPress = {
               navController.navigate("chat")
           })
        }
    }
}



@Composable
fun CustomeSurface(name:Message,onClick: (Message)->Unit,onLongPress:(Message) -> Unit,userName:String){
    Log.e("conn-->>>23",name.liked.toString())

    Card ( modifier = Modifier.combinedClickable(onDoubleClick = { onClick(name) }) {  }
        .padding(10.dp).combinedClickable(onLongClick = {onLongPress(name)}) {  }
        .background(color = Color.White), shape = RoundedCornerShape(size = 16.dp)) {
        Box( // Keeps everything tight
modifier = Modifier.fillMaxWidth().background(color = Color.White)
        ) {
     Row(horizontalArrangement = if(userName == name.userName)  Arrangement.End else Arrangement.Start, modifier = Modifier.fillMaxWidth()) {


         Column(
             modifier = Modifier.background(color = if(userName == name.userName) Color(0xFF075E54) else Color(0xFF2C3539)).wrapContentWidth()
         ) {
             name.userName?.let {
                 Box(modifier = Modifier.wrapContentHeight()) {


                     Text(
                         text = it, fontSize = 16.sp,
                         fontWeight = FontWeight(500), color = Color(0xFFFF6700),
                         textAlign = TextAlign.Left,
                         modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp),

                     )
                 }
             }
             name?.message?.let {
                 Text(
                     text = it,
                     fontSize = 15.sp,
                     fontWeight = FontWeight(350),
                     modifier = Modifier.padding(8.dp),
                     color = Color.White
                 )
             }

             if (name.reactionCode != null) {
                 Row(
                     modifier = Modifier
                         .wrapContentWidth().align(Alignment.End)
                         .padding(end = 6.dp, bottom = 6.dp),

                     ) {
                     Text(text = name.reactionCode, fontSize = 16.sp)
                 }
             }

         }
     }
        }
    }

}

@Composable
fun CustomImageCard(){
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()){

    Card( shape = CircleShape, border = BorderStroke(width = 1.dp, color = Color.Green), modifier = Modifier.padding(8.dp)) {
            Image(painter = rememberAsyncImagePainter(model = "https://www.vhv.rs/dpng/d/6-69774_jetpack-android-hd-png-download.png") , contentDescription = "oo", modifier = Modifier.size(150.dp), contentScale = ContentScale.Crop)

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(connected:Boolean,onLineUserCount:Int){
    val text = if (connected) "Connected" else "App"
    TopAppBar(title = { Text(text) }, navigationIcon = { IconButton(onClick = {}) { Icon(Icons.Filled.ArrowBack, contentDescription = "") } }, actions = {
        Text(text="$onLineUserCount online", color = Purple40, fontSize = 25.sp)
    })
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ComposeLearningTheme {
        NavigationSetup()
    }
}