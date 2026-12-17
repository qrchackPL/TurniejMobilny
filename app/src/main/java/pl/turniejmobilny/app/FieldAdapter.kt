
package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.constraintlayout.widget.Group
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Field

class FieldAdapter(
    private val fields: List<Field>,
    private val onDeleteConfirmed: (Field) -> Unit
) : RecyclerView.Adapter<FieldAdapter.FieldViewHolder>()
{
    private var confirmingFieldId: Long? = null

    class FieldViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtFieldName)

        val normalContent: Group = itemView.findViewById(R.id.fieldContent)
        val deleteConfirmation: View = itemView.findViewById(R.id.deleteConfirmation)

        val deleteButton: ImageButton = itemView.findViewById(R.id.btnDeleteField)
        val confirmButton: ImageButton = itemView.findViewById(R.id.btnItemDeleteConf)
        val cancelButton: ImageButton = itemView.findViewById(R.id.btnItemDeleteCanc)

        val itemName: TextView = itemView.findViewById(R.id.txtItemName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FieldViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_field, parent, false)

        return FieldViewHolder(view)
    }

    override fun onBindViewHolder(holder: FieldViewHolder, position: Int)
    {
        val field = fields[position]

        holder.name.text = field.name
        holder.itemName.text = field.name

        val isConfirming = confirmingFieldId == field.id

        holder.normalContent.visibility =
            if (isConfirming) View.GONE else View.VISIBLE

        holder.deleteConfirmation.visibility =
            if (isConfirming) View.VISIBLE else View.GONE

        holder.deleteButton.setOnClickListener {
            val previousPosition = fields.indexOfFirst {
                it.id == confirmingFieldId
            }

            confirmingFieldId = field.id

            if (previousPosition >= 0)
                notifyItemChanged(previousPosition)

            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION)
                notifyItemChanged(currentPosition)
        }

        holder.cancelButton.setOnClickListener {
            confirmingFieldId = null

            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION)
                notifyItemChanged(currentPosition)
        }

        holder.confirmButton.setOnClickListener {
            confirmingFieldId = null

            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION)
                notifyItemChanged(currentPosition)

            onDeleteConfirmed(field)
        }
    }

    override fun getItemCount(): Int
    {
        return fields.size
    }
}
