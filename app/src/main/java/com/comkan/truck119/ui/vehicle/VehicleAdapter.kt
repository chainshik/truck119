package com.comkan.truck119.ui.vehicle

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.comkan.truck119.data.vehicle.VehicleDto

class VehicleAdapter(
    private val items: List<VehicleDto>,
    private val onEdit: (VehicleDto) -> Unit,
    private val onDelete: (VehicleDto) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    private fun ViewGroup.dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val context = parent.context

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(parent.dp(18), parent.dp(18), parent.dp(18), parent.dp(18))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = parent.dp(10).toFloat()
            }
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = parent.dp(18)
            }
        }

        val title = TextView(context).apply {
            textSize = 24f
            setTextColor(Color.parseColor("#111111"))
            typeface = Typeface.DEFAULT_BOLD
        }

        val desc = TextView(context).apply {
            textSize = 20f
            setTextColor(Color.parseColor("#555555"))
            setPadding(0, parent.dp(8), 0, parent.dp(18))
        }

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val btnEdit = TextView(context).apply {
            text = "✏️ 수정"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#4CAF50"))
                cornerRadius = parent.dp(8).toFloat()
            }
        }

        val btnDelete = TextView(context).apply {
            text = "🗑 삭제"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F44336"))
                cornerRadius = parent.dp(8).toFloat()
            }
        }

        row.addView(
            btnEdit,
            LinearLayout.LayoutParams(0, parent.dp(42), 1f)
        )

        row.addView(
            btnDelete,
            LinearLayout.LayoutParams(0, parent.dp(42), 1f).apply {
                marginStart = parent.dp(10)
            }
        )

        root.addView(title)
        root.addView(desc)
        root.addView(row)

        return VehicleViewHolder(root, title, desc, btnEdit, btnDelete)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) {
        val item = items[position]

        val vehicleNumber = item.vehicle_number ?: "-"
        val mainText = if (item.is_main == 1) "대표차량" else "등록차량"

        holder.title.text = "$vehicleNumber  ·  $mainText"

        holder.desc.text =
            "제조사: ${item.brand_name ?: "-"}\n" +
                    "모델: ${item.model_name ?: "-"}\n" +
                    "차종: ${item.type_name ?: "-"}\n" +
                    "연식: ${item.year ?: "-"}\n" +
                    "주행거리: ${item.odometer_km ?: 0}km"

        holder.btnEdit.setOnClickListener {
            onEdit(item)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class VehicleViewHolder(
        root: LinearLayout,
        val title: TextView,
        val desc: TextView,
        val btnEdit: TextView,
        val btnDelete: TextView
    ) : RecyclerView.ViewHolder(root)
}