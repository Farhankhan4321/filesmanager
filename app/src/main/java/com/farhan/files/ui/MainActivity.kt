package com.farhan.files.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farhan.files.R
import com.farhan.files.adapter.FileAdapter
import com.farhan.files.model.FileItem
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var pathView: TextView
    private lateinit var emptyView: TextView
    private lateinit var adapter: FileAdapter
    private lateinit var adView: AdView

    private var currentDir: File = Environment.getExternalStorageDirectory()

    private val storagePermissionRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.title = getString(R.string.app_name)

        recyclerView = findViewById(R.id.recyclerView)
        pathView = findViewById(R.id.pathView)
        emptyView = findViewById(R.id.emptyView)
        adView = findViewById(R.id.adView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = FileAdapter(
            items = emptyList(),
            onClick = { item -> onItemClick(item) },
            onMoreClick = { item, anchor -> showItemMenu(item, anchor) }
        )
        recyclerView.adapter = adapter

        // Init AdMob and load banner
        MobileAds.initialize(this) {}
        adView.loadAd(AdRequest.Builder().build())

        checkStoragePermissionAndLoad()
    }

    // ---------- Permissions ----------

    private fun checkStoragePermissionAndLoad() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                loadDirectory(currentDir)
            } else {
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.app_name))
                    .setMessage(getString(R.string.storage_permission_needed))
                    .setPositiveButton(getString(R.string.grant_permission)) { _, _ ->
                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        intent.data = Uri.parse("package:$packageName")
                        startActivity(intent)
                    }
                    .setCancelable(false)
                    .show()
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    storagePermissionRequestCode
                )
            } else {
                loadDirectory(currentDir)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-check in case user just granted permission from Settings
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            loadDirectory(currentDir)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == storagePermissionRequestCode &&
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            loadDirectory(currentDir)
        } else {
            Toast.makeText(this, getString(R.string.storage_permission_needed), Toast.LENGTH_LONG).show()
        }
    }

    // ---------- Directory loading ----------

    private fun loadDirectory(dir: File) {
        currentDir = dir
        pathView.text = dir.absolutePath

        val files = dir.listFiles()?.sortedWith(
            compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() }
        ) ?: emptyList()

        val items = files.map { FileItem(it) }
        adapter.updateItems(items)
        emptyView.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun onItemClick(item: FileItem) {
        if (item.isDirectory) {
            loadDirectory(item.file)
        } else {
            openFile(item.file)
        }
    }

    private fun openFile(file: File) {
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this, "$packageName.fileprovider", file
            )
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, contentResolver.getType(uri))
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Ye file open nahi ho saki", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        val parent = currentDir.parentFile
        if (parent != null && currentDir != Environment.getExternalStorageDirectory()) {
            loadDirectory(parent)
        } else {
            super.onBackPressed()
        }
    }

    // ---------- Rename / Delete / New folder ----------

    private fun showItemMenu(item: FileItem, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(getString(R.string.rename))
        popup.menu.add(getString(R.string.delete))
        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                getString(R.string.rename) -> showRenameDialog(item)
                getString(R.string.delete) -> confirmDelete(item)
            }
            true
        }
        popup.show()
    }

    private fun showRenameDialog(item: FileItem) {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.setText(item.name)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.rename))
            .setView(input)
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    val newFile = File(item.file.parentFile, newName)
                    item.file.renameTo(newFile)
                    loadDirectory(currentDir)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun confirmDelete(item: FileItem) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete))
            .setMessage("\"${item.name}\" delete karna hai?")
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                item.file.deleteRecursively()
                loadDirectory(currentDir)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    fun createNewFolder() {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.new_folder))
            .setView(input)
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    File(currentDir, name).mkdirs()
                    loadDirectory(currentDir)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}
