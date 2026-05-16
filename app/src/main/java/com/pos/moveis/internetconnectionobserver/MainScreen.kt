package com.pos.moveis.internetconnectionobserver

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MainScreen(
    viewModel: ConnectivityViewModel
) {

    val isConnected by viewModel
        .isConnected
        .collectAsStateWithLifecycle()

    val operatorName = viewModel.operatorName

    val context = LocalContext.current

    var network5GStatus by remember {
        mutableStateOf("Verificando 5G...")
    }

    var hasPermission by remember {

        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            hasPermission = granted

            if (!granted) {
                network5GStatus = "Permissão negada"
            }
        }

    LaunchedEffect(Unit) {

        if (!hasPermission) {

            permissionLauncher.launch(
                Manifest.permission.READ_PHONE_STATE
            )
        }
    }

    LaunchedEffect(hasPermission) {

        if (!hasPermission) return@LaunchedEffect

        try {

            val telephonyManager =
                context.getSystemService(
                    Context.TELEPHONY_SERVICE
                ) as TelephonyManager

            // Android 12+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                telephonyManager.registerTelephonyCallback(
                    context.mainExecutor,
                    object : TelephonyCallback(),
                        TelephonyCallback.DisplayInfoListener {

                        override fun onDisplayInfoChanged(
                            telephonyDisplayInfo: TelephonyDisplayInfo
                        ) {

                            val overrideNetworkType =
                                telephonyDisplayInfo.overrideNetworkType

                            val is5G =
                                overrideNetworkType ==
                                        TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA ||
                                        overrideNetworkType ==
                                        TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED ||
                                        telephonyManager.dataNetworkType ==
                                        TelephonyManager.NETWORK_TYPE_NR

                            network5GStatus =
                                if (is5G) {
                                    "Conectado em 5G"
                                } else {
                                    "Não está em 5G"
                                }
                        }
                    }
                )
            }

            // Android 11
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

                val listener = object : PhoneStateListener() {

                    override fun onDisplayInfoChanged(
                        telephonyDisplayInfo: TelephonyDisplayInfo
                    ) {

                        val overrideNetworkType =
                            telephonyDisplayInfo.overrideNetworkType

                        val is5G =
                            overrideNetworkType ==
                                    TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA ||
                                    overrideNetworkType ==
                                    TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED ||
                                    telephonyManager.dataNetworkType ==
                                    TelephonyManager.NETWORK_TYPE_NR

                        network5GStatus =
                            if (is5G) {
                                "Conectado em 5G"
                            } else {
                                "Não está em 5G"
                            }
                    }
                }

                telephonyManager.listen(
                    listener,
                    PhoneStateListener.LISTEN_DISPLAY_INFO_CHANGED
                )
            }

        } catch (e: SecurityException) {

            network5GStatus =
                "Sem permissão para acessar rede"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Status da Conectividade",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text =
                        if (isConnected) {
                            "Internet disponível"
                        } else {
                            "Sem internet"
                        },
                    fontSize = 18.sp
                )

                Text(
                    text = "Operadora: ${operatorName ?: "Desconhecida"}",
                    fontSize = 18.sp
                )

                Text(
                    text = network5GStatus,
                    fontSize = 18.sp
                )
            }
        }
    }
}