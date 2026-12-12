        loading1 = true
        requestBalance(context, 0, sim1) { r1 ->
            result1 = r1
            loading1 = false
            loading2 = true
            requestBalance(context, 1, sim2) { r2 ->
                result2 = r2
                loading2 = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            refresh()
        } else {
            result1 = "Permission denied. Allow Phone permission in app settings."
            result2 = ""
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("TRIBALANCE", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Dual SIM balance dashboard", fontSize = 14.sp)

            SimCard("SIM 1", sim1, { sim1 = it }, result1, loading1)
            SimCard("SIM 2", sim2, { sim2 = it }, result2, loading2)

            Button(
                onClick = {
                    if (hasPermissions(context)) {
                        refresh()
                    } else {
                        permissionLauncher.launch(requiredPermissions)
                    }
                },
                enabled = !loading1 && !loading2,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh")
            }
        }
    }
}
