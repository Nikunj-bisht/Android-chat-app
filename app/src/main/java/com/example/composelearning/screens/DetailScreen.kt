package com.example.composelearning.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composelearning.CustomImageCard
import com.example.composelearning.NavigationSetup
import com.example.composelearning.TopBar
import com.example.composelearning.codeUtil.DataManager
import com.example.composelearning.ui.theme.ComposeLearningTheme

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailScreen(onPress:()->Unit){
    val name = remember { mutableStateOf("") }
    val context = LocalContext.current
    val dataManagerInstance = remember(context) { DataManager(context) }
    Scaffold(topBar = {  }, modifier = Modifier.safeDrawingPadding()) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {


        CustomImageCard()
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(label = { Text("Name") }, value = name.value, onValueChange = {name.value = it}, leadingIcon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "") })
            Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {
         dataManagerInstance.saveData("name",name.value);
            onPress();
        }, shape = RoundedCornerShape(10.dp)) {
             Text(text = "Enter Chat")
        }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ComposeLearningTheme {
        DetailScreen({})
    }
}