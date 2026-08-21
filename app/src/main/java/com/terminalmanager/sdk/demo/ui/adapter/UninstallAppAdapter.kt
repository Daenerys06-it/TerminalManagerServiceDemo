package com.terminalmanager.sdk.demo.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.kozen.terminalmanager.TerminalManager
import com.terminalmanager.sdk.demo.ui.utils.AppInfo
import com.terminalmanager.sdk.demo.databinding.ItemLayoutBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.util.Log

class UninstallAppAdapter(
    private val context: Context,
    private val itemList: MutableList<AppInfo>,
    private val lifecycleOwner: LifecycleOwner
) : RecyclerView.Adapter<UninstallAppAdapter.ItemViewHolder>() {
    var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding: ItemLayoutBinding = ItemLayoutBinding.inflate(
            LayoutInflater.from(context), parent, false
        )
        return ItemViewHolder(binding, this)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bindAction(itemList[holder.adapterPosition])
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    fun uninstallApp() {
        if (selectedPosition != -1 && itemList.isNotEmpty()) {
            lifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                val result = TerminalManager.resourceManager?.unInstall(itemList[selectedPosition].packageName)
                
                lifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
                    when (result) {
                        0 -> {
                            // 成功：删除元素并更新UI
                            val removedItem = itemList.removeAt(selectedPosition)
                            if (selectedPosition >= 0) {
                                notifyItemRemoved(selectedPosition)
                            }
                        }
                        else -> {
                            // 失败：不更新UI，错误提示已在 Application 中处理
                            Log.e("UninstallAppAdapter", "Uninstall failed with error code: $result")
                        }
                    }
                }
            }
        }
    }

    class ItemViewHolder(val binding: ItemLayoutBinding, val adapter: UninstallAppAdapter) :
        RecyclerView.ViewHolder(binding.root) {
        fun bindAction(info: AppInfo) {
            binding.listUninstallItemTitle.text = info.name
            binding.listUninstallItemImg.setImageDrawable(info.icon)
            binding.listUninstallItemCheckBtn.isChecked =
                adapterPosition == adapter.selectedPosition
            binding.listUninstallItemCheckBtn.setOnCheckedChangeListener(object :
                OnCheckedChangeListener {
                override fun onCheckedChanged(
                    buttonView: CompoundButton?, isChecked: Boolean
                ) {
                    if (isChecked) {
                        if (adapter.selectedPosition != -1) {
                            adapter.notifyItemChanged(adapter.selectedPosition)
                        }
                        adapter.selectedPosition = adapterPosition
                        adapter.notifyItemChanged(adapter.selectedPosition)
                    }
                }
            })
        }
    }
}