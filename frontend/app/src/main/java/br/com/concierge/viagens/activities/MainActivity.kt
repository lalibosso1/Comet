package br.com.concierge.viagens.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.com.concierge.viagens.navigation.ConciergeNavigation
import br.com.concierge.viagens.theme.ConciergeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ConciergeTheme { ConciergeNavigation() } }
    }
}
