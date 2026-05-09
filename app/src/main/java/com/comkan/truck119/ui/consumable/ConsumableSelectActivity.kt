package com.comkan.truck119.ui.consumable

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.comkan.truck119.data.consumable.ConsumableDto
import com.comkan.truck119.data.consumable.ConsumableRepository
import com.comkan.truck119.databinding.ActivityConsumableSelectBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConsumableSelectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsumableSelectBinding
    private lateinit var adapter: ConsumableSelectAdapter

    private val repository = ConsumableRepository()
    private val allItems = mutableListOf<ConsumableDto>()
    private val selectedIds = mutableSetOf<Long>()

    private var vehicleId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityConsumableSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vehicleId = intent.getLongExtra("vehicle_id", 0L)

        if (vehicleId <= 0L) {
            Toast.makeText(this, "차량 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val selectedIdText = intent.getStringExtra("selected_consumable_ids") ?: ""
        selectedIdText.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .forEach { selectedIds.add(it) }

        setupRecyclerView()
        setupClickEvents()
        setupSearch()
        loadConsumables()
    }

    private fun setupRecyclerView() {
        adapter = ConsumableSelectAdapter(
            mutableListOf(),
            selectedIds
        )

        binding.recyclerConsumableSelect.layoutManager = LinearLayoutManager(this)
        binding.recyclerConsumableSelect.adapter = adapter
    }

    private fun setupClickEvents() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnComplete.setOnClickListener {
            completeSelection()
        }
    }

    private fun setupSearch() {
        binding.edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterItems(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadConsumables() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.list(vehicleId)

            withContext(Dispatchers.Main) {
                if (result.success) {
                    val sortedList = (result.data ?: emptyList())
                        .filter { it.is_used == 1 }
                        .sortedWith(
                            compareBy<ConsumableDto> { it.category_name ?: "" }
                                .thenBy { it.custom_name ?: it.item_name ?: "" }
                        )

                    allItems.clear()
                    allItems.addAll(sortedList)

                    adapter.replaceAll(allItems)
                } else {
                    Toast.makeText(
                        this@ConsumableSelectActivity,
                        result.message ?: "소모품 목록을 불러오지 못했습니다.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun filterItems(keyword: String) {
        val q = keyword.trim()

        if (q.isEmpty()) {
            adapter.replaceAll(allItems)
            return
        }

        val filtered = allItems.filter {
            val name = it.custom_name ?: it.item_name ?: ""
            val category = it.category_name ?: ""

            name.contains(q, ignoreCase = true) ||
                    category.contains(q, ignoreCase = true)
        }

        adapter.replaceAll(filtered)
    }

    private fun completeSelection() {
        val selectedItems = allItems.filter { selectedIds.contains(it.id) }

        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "선택한 소모품이 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val ids = selectedItems.joinToString(",") { it.id.toString() }
        val names = selectedItems.joinToString(",") {
            it.custom_name ?: it.item_name ?: "소모품"
        }

        val resultIntent = Intent().apply {
            putExtra("selected_consumable_ids", ids)
            putExtra("selected_consumable_names", names)
        }

        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}