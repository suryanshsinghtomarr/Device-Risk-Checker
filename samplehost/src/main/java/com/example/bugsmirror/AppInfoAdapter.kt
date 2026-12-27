package com.example.bugsmirror

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.riskchecker.AppInfo

class AppInfoAdapter(
    private var apps: List<AppInfo> = emptyList(),
    private val onItemClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppInfoAdapter.AppViewHolder>() {

    fun submitList(newApps: List<AppInfo>) {
        apps = newApps
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app_info, parent, false)
        return AppViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(apps[position])
    }

    override fun getItemCount(): Int = apps.size

    class AppViewHolder(
        itemView: View,
        private val onItemClick: (AppInfo) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val ivIcon: ImageView = itemView.findViewById(R.id.ivAppIcon)
        private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)
        private val tvPackageName: TextView = itemView.findViewById(R.id.tvPackageName)
        private val tvMatchedLabels: TextView = itemView.findViewById(R.id.tvMatchedLabels)
        private val tvSystemTag: TextView = itemView.findViewById(R.id.tvSystemTag)

        fun bind(app: AppInfo) {
            tvAppName.text = app.appName
            tvPackageName.text = app.packageName
            tvMatchedLabels.text = "Matched: " + app.matchedLabels.joinToString(", ")

            if (app.icon != null) {
                ivIcon.setImageDrawable(app.icon)
            } else {
                ivIcon.setImageResource(android.R.drawable.sym_def_app_icon)
            }

            if (app.isSystemApp) {
                tvSystemTag.visibility = View.VISIBLE
            } else {
                tvSystemTag.visibility = View.GONE
            }

            itemView.setOnClickListener {
                onItemClick(app)
            }
        }
    }
}
