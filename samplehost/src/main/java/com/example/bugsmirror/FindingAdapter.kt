package com.example.bugsmirror

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.riskchecker.Finding

class FindingAdapter(
    private var findings: List<Finding> = emptyList()
) : RecyclerView.Adapter<FindingAdapter.FindingViewHolder>() {

    fun submitList(newFindings: List<Finding>) {
        findings = newFindings
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FindingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_finding, parent, false)
        return FindingViewHolder(view)
    }

    override fun onBindViewHolder(holder: FindingViewHolder, position: Int) {
        holder.bind(findings[position])
    }

    override fun getItemCount(): Int = findings.size

    class FindingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvFindingTitle)
        private val tvSeverity: TextView = itemView.findViewById(R.id.tvFindingSeverity)
        private val tvDetails: TextView = itemView.findViewById(R.id.tvFindingDetails)

        fun bind(finding: Finding) {
            tvTitle.text = finding.title
            tvSeverity.text = finding.severity.uppercase()
            tvDetails.text = finding.details

            val color = when (finding.severity.uppercase()) {
                "HIGH" -> Color.parseColor("#D32F2F")   // Red
                "MEDIUM" -> Color.parseColor("#F57C00") // Orange
                "LOW" -> Color.parseColor("#FBC02D")    // Yellow/Amber
                else -> Color.parseColor("#757575")
            }
            tvSeverity.setBackgroundColor(color)
        }
    }
}
