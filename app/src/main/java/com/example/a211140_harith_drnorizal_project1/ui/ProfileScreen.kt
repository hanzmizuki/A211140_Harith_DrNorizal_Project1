package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.R
import com.example.a211140_harith_drnorizal_project1.data.UserProfile
import com.example.a211140_harith_drnorizal_project1.data.isValidEmail
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// PROFILE SCREEN
// ViewModel update -> Home header & Account card terus tunjuk nama baru.
@Composable
fun ProfileScreen(
    profile: UserProfile,
    onSaveClick: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    var name by rememberSaveable { mutableStateOf(profile.name) }
    var address by rememberSaveable { mutableStateOf(profile.address) }
    var meterNo by rememberSaveable { mutableStateOf(profile.meterNo) }
    var email by rememberSaveable { mutableStateOf(profile.email) }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var emailError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Profile picture",
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = profile.name, color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
        Text(text = "Account ${profile.accountNo}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(4.dp))
        // LAB 4: status verify ikut email yang disimpan dalam ViewModel
        Text(
            text = if (profile.isVerified) "Verified account" else "Unverified - add a valid email to verify",
            color = if (profile.isVerified) colors.primary else colors.tertiary,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Edit details", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Full name") },
                    singleLine = true,
                    isError = nameError,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                if (nameError) {
                    Text(text = "Name cannot be empty.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = false
                    },
                    label = { Text("Email") },
                    placeholder = { Text("e.g. youremail@gmail.com") },
                    singleLine = true,
                    isError = emailError,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (emailError) {
                    Text(text = "Please enter a valid email.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = meterNo,
                    onValueChange = {  },
                    label = { Text("Meter no.") },
                    singleLine = true,
                    readOnly = true,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        nameError = name.isBlank()

                        emailError = email.isNotBlank() && !isValidEmail(email.trim())

                        if (!nameError && !emailError) {
                            // copy(): kekalkan accountNo, tukar field lain sahaja
                            onSaveClick(
                                profile.copy(
                                    name = name.trim(),
                                    address = address.trim(),
                                    meterNo = meterNo.trim(),
                                    email = email.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Save", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = UserProfile("John Smith", "ASI12313", "No. 12, Jalan Air Jernih, Bangi", "MTR-0098712"),
                onSaveClick = {}
            )
        }
    }
}
