package upca.example.lidil.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import upca.example.lidil.R
import upca.example.lidil.ui.viewmodel.AuthViewModel

@Composable
fun LoginView(onLogin: () -> Unit, onRegister: () -> Unit, onRecover: () -> Unit) {
    val vm = remember { AuthViewModel() }
    var email by remember { mutableStateOf("") }; var pass by remember { mutableStateOf("") }; var error by remember { mutableStateOf<String?>(null) }
    AuthLayout("Bem-vindo à Lidil", "Gestão simples e organizada da sua loja") {
        OutlinedTextField(email, { email = it; error = null }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(pass, { pass = it; error = null }, label = { Text("Palavra-passe") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { error = vm.validateLogin(email, pass); if (error == null) onLogin() }, modifier = Modifier.fillMaxWidth()) { Text("Iniciar sessão") }
        TextButton(onClick = onRecover) { Text("Esqueci-me da palavra-passe") }
        TextButton(onClick = onRegister) { Text("Ainda não tens conta? Regista-te") }
        Text("Modo demonstração: a autenticação Firebase será ligada posteriormente.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun RegisterView(onBack: () -> Unit) {
    val vm = remember { AuthViewModel() }
    var name by remember { mutableStateOf("") }; var email by remember { mutableStateOf("") }; var pass by remember { mutableStateOf("") }; var confirm by remember { mutableStateOf("") }; var feedback by remember { mutableStateOf<String?>(null) }
    AuthLayout("Criar conta", "Registo de colaborador") {
        OutlinedTextField(name, { name = it }, label = { Text("Nome completo") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pass, { pass = it }, label = { Text("Palavra-passe") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirm, { confirm = it }, label = { Text("Confirmar palavra-passe") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        feedback?.let { Text(it, color = if (it.startsWith("Registo")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        Button(onClick = { feedback = vm.validateRegistration(name, email, pass, confirm) ?: "Registo validado. A criação real da conta ficará disponível com Firebase." }, modifier = Modifier.fillMaxWidth()) { Text("Registar") }
        TextButton(onClick = onBack) { Text("Voltar ao início de sessão") }
    }
}

@Composable
fun RecoverView(onBack: () -> Unit) {
    val vm = remember { AuthViewModel() }
    var email by remember { mutableStateOf("") }; var feedback by remember { mutableStateOf<String?>(null) }
    AuthLayout("Recuperar conta", "Indica o email associado à tua conta") {
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        feedback?.let { Text(it, color = if (it.startsWith("Pedido")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        Button(onClick = { feedback = vm.validateRecovery(email) ?: "Pedido validado. O envio do email será ativado quando ligares o Firebase." }, modifier = Modifier.fillMaxWidth()) { Text("Recuperar palavra-passe") }
        TextButton(onClick = onBack) { Text("Voltar") }
    }
}

@Composable
private fun AuthLayout(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(22.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(5.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                upca.example.lidil.ui.components.LidilLogo(modifier = Modifier.padding(bottom = 8.dp))
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Text(subtitle, modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
            }
        }
    }
}
