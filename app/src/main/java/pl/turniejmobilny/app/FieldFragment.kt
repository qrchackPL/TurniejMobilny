
package pl.turniejmobilny.app

import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider

class FieldFragment : Fragment(R.layout.fragment_field)
{
    private lateinit var recyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerFields)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<FloatingActionButton>(R.id.btnAddField)
            .setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, FieldEditFragment())
                    .addToBackStack(null)
                    .commit()
            }

        loadFields()
    }

    override fun onResume()
    {
        super.onResume()
        loadFields()
    }

    private fun loadFields()
    {
        lifecycleScope.launch        {
            val database = DatabaseProvider.getDatabase(requireContext())
            val fields = database.fieldDao().getAllFields()

            recyclerView.adapter = FieldAdapter(fields) { field ->
                lifecycleScope.launch                {
                    try
                    {
                        database.fieldDao().deleteField(field)

                        Toast.makeText(
                            requireContext(),
                            "Usunięto boisko: ${field.name}",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadFields()
                    }
                    catch (e: SQLiteConstraintException)
                    {
                        Toast.makeText(
                            requireContext(),
                            "Nie wolno usunąć boiska używanego w rezerwacji",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}
