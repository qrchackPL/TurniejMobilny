
package pl.turniejmobilny.app

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import pl.turniejmobilny.app.data.entity.Field

class FieldEditFragment : Fragment(R.layout.fragment_field_edit)
{
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        val txtName = view.findViewById<EditText>(R.id.txtFieldName)
        val btnSave = view.findViewById<Button>(R.id.btnSaveField)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelField)

        btnSave.setOnClickListener {
            val name = txtName.text.toString().trim()

            if (name.isEmpty())
            {
                txtName.error = "Podaj nazwę boiska"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val database = DatabaseProvider.getDatabase(requireContext())

                database.fieldDao().insertField(
                    Field(name = name)
                )

                Toast.makeText(
                    requireContext(),
                    "Dodano boisko: $name",
                    Toast.LENGTH_SHORT
                ).show()

                parentFragmentManager.popBackStack()
            }
        }

        btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
