import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pos.moveis.internetconnectionobserver.NetworkUtil
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NetworkViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val observer =
        NetworkUtil(application)

    private val _networkStatus =
        MutableStateFlow(
            NetworkUtil.Status.Unavailable
        )

    val networkStatus: StateFlow<NetworkUtil.Status>
            = _networkStatus.asStateFlow()

    init {

        viewModelScope.launch {

            observer.observe()
                .collect {

                    _networkStatus.value = it
                }
        }
    }
}