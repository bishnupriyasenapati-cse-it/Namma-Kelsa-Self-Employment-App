package com.example.nammakelsa

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkerAdapter(
    private val workerList: ArrayList<WorkerModel>
) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {

    class WorkerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvSkill: TextView = itemView.findViewById(R.id.tvSkill)
        val tvAvailable: TextView = itemView.findViewById(R.id.tvAvailable)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkerViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_worker, parent, false)

        return WorkerViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkerViewHolder,
        position: Int
    ) {
        val worker = workerList[position]

        holder.tvName.text =
            if (worker.name.isNotEmpty()) worker.name else "Worker Name"

        holder.tvLocation.text =
            if (worker.location.isNotEmpty()) worker.location else "Location not added"

        holder.tvPrice.text =
            if (worker.price.isNotEmpty()) {
                "₹ ${worker.price}/day"
            } else {
                "₹ Not added/day"
            }

        holder.tvSkill.text =
            if (worker.skill.isNotEmpty()) worker.skill else "Skill not added"

        holder.tvAvailable.text =
            if (worker.available) {
                "Available Today"
            } else {
                "Not Available"
            }

        holder.itemView.setOnClickListener {

            if (worker.workerId.isEmpty()) {
                return@setOnClickListener
            }

            val intent = Intent(
                holder.itemView.context,
                WorkerDetailsActivity::class.java
            )

            intent.putExtra("workerId", worker.workerId)
            intent.putExtra("workerName", worker.name)
            intent.putExtra("location", worker.location)
            intent.putExtra("skill", worker.skill)
            intent.putExtra("price", worker.price)
            intent.putExtra("available", worker.available)
            intent.putExtra("phone", worker.phone)
            intent.putExtra("experience", worker.experience)
            intent.putExtra("description", worker.description)

            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return workerList.size
    }
}