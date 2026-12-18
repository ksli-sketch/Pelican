package com.deniscerri.ytdl.ui.more.terminal

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavArgument
import androidx.navigation.NavGraph
import androidx.navigation.NavType
import androidx.navigation.fragment.NavHostFragment
import com.deniscerri.ytdl.R
import com.deniscerri.ytdl.database.viewmodel.TerminalViewModel
import com.deniscerri.ytdl.ui.BaseActivity
import com.deniscerri.ytdl.util.FileUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.properties.Delegates


class TerminalActivity : BaseActivity() {
    lateinit var terminalViewModel: TerminalViewModel
    private lateinit var navHostFragment: NavHostFragment
    private lateinit var graph: NavGraph

    @SuppressLint("SetTextI18n")
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terminal)
        terminalViewModel = ViewModelProvider(this)[TerminalViewModel::class.java]
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        var text : String? = null
        if (intent.action == Intent.ACTION_SEND && intent.type != null) {
            // Any app can send this. The text is typed into a shell, so it is passed as one
            // quoted word: a newline in it would otherwise run commands right away.
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            text = if (sharedText == null){
                val uri = if (Build.VERSION.SDK_INT >= 33){
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                }else{
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                uri?.path?.takeIf { it.isNotBlank() }?.let {
                    // formatPath is meant for folders and ends the path with a slash
                    "-a ${ShellQuote.quote(FileUtil.formatPath(it).removeSuffix("/"))}"
                }
            }else{
                ShellQuote.quote(sharedText).takeIf { sharedText.isNotBlank() }
            }
        }
        navHostFragment = supportFragmentManager.findFragmentById(R.id.frame_layout) as NavHostFragment
        graph = navHostFragment.navController.navInflater.inflate(R.navigation.terminal_graph)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                terminalViewModel.isBoundState.collect { isBound ->
                    if (isBound) {
                        val bundle = Bundle()
                        val count = terminalViewModel.sessionBinder?.getService()?.sessionList?.keys?.count() ?: 0
                        if (count == 0){
                            bundle.putString("share", text ?: "")
                            graph.setStartDestination(R.id.terminalFragment)
                            graph.findNode(graph.startDestinationId)?.addArgument("share", NavArgument.Builder()
                                .setType(NavType.StringType)
                                .setDefaultValue(text ?: "")
                                .build()
                            )
                        }
                        navHostFragment.navController.setGraph(graph, bundle)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        terminalViewModel.startAndBindService(this)
    }

    override fun onStop() {
        super.onStop()
        terminalViewModel.unbindService(this)
    }
}