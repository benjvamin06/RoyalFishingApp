package cl.royalfishing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.royalfishing.core.designsystem.RoyalFishingTheme
import cl.royalfishing.data.CartViewModel
import cl.royalfishing.data.FavoritesViewModel
import cl.royalfishing.data.SearchViewModel
import cl.royalfishing.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoyalFishingTheme {
                val cartVm: CartViewModel = viewModel()
                val searchVm: SearchViewModel = viewModel()
                val favoritesVm: FavoritesViewModel = viewModel()
                AppNavHost(cartVm, searchVm, favoritesVm)
            }
        }
    }
}