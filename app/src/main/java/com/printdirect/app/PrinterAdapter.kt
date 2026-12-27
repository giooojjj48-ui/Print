package com.printdirect.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PrinterAdapter(
    private var items: List<PrinterModel>,
    private val onSelect: (PrinterModel, String) -> Unit
) : RecyclerView.Adapter<PrinterAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvItemName)
        val tvMeta: TextView = v.findViewById(R.id.tvItemMeta)
        val btnUsb: Button = v.findViewById(R.id.btnPickUsb)
        val btnWifi: Button = v.findViewById(R.id.btnPickWifi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_printer, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.tvName.text = p.fullName
        val colorTxt = if (p.color) "Color" else "B&W"
        holder.tvMeta.text = "${p.type} • $colorTxt • ${p.protocol}"
        holder.btnUsb.visibility = if (p.usb) View.VISIBLE else View.GONE
        holder.btnWifi.visibility = if (p.wifi) View.VISIBLE else View.GONE
        holder.btnUsb.setOnClickListener { onSelect(p, "usb") }
        holder.btnWifi.setOnClickListener { onSelect(p, "wifi") }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<PrinterModel>) {
        items = newItems
        notifyDataSetChanged()
    }
}
