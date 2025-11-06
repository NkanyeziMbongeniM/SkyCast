package com.example.weatherappwithfragments.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherappwithfragments.R
import com.example.weatherappwithfragments.models.DailyForecast
import com.squareup.picasso.Picasso
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class FiveDayAdapter(
    private val onItemClick: (DailyForecast) -> Unit
) : RecyclerView.Adapter<FiveDayAdapter.ViewHolder>() {

    private val items: MutableList<DailyForecast> = mutableListOf()
    

    fun submitList(newItems: List<DailyForecast>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.weather_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.textViewDate.text = formatDate(item.Date)
        holder.textViewDescription.text = item.Day.IconPhrase
        holder.textViewMax.text = "${item.Temperature.Maximum.Value.toInt()}°${item.Temperature.Maximum.Unit}"
        holder.textViewMin.text = "${item.Temperature.Minimum.Value.toInt()}°${item.Temperature.Minimum.Unit}"

            // Load weather icon from local drawables
            val iconResource = getWeatherIconResource(holder.itemView.context, item.Day.Icon)
            android.util.Log.d("FiveDayAdapter", "Loading local weather icon: ${item.Day.Icon} -> $iconResource")
            holder.imageViewIcon.setImageResource(iconResource)
            
            // Add click listener
            holder.itemView.setOnClickListener {
                onItemClick(item)
            }
    }


    private fun getWeatherIconResource(context: android.content.Context, iconNumber: Int): Int {
        val resourceName = when (iconNumber) {
            1 -> "icon_01sunny"
            2 -> "icon_02mostlysunny"
            3 -> "icon_03partlysunny"
            4 -> "icon_04intermittentclouds"
            5 -> "icon_05hazy"
            6 -> "icon_06mostlycloudy"
            7 -> "icon_07cloudy"
            8 -> "icon_08dreary"
            11 -> "icon_11fog"
            12 -> "icon_12showers"
            13 -> "icon_13mostlycloudyshowers"
            14 -> "icon_14partlysunnyshowers"
            15 -> "icon_15thunderstorms"
            16 -> "icon_16mostlycloudytshow"
            17 -> "icon_17partlysunnytshow"
            18 -> "icon_18rain"
            19 -> "icon_19flurries"
            20 -> "icon_20mostlycloudyflurries"
            21 -> "icon_21partlysunnyflurries"
            22 -> "icon_22snow"
            23 -> "icon_23mostlycloudysnow"
            24 -> "icon_24ice"
            25 -> "icon_25sleet"
            26 -> "icon_26freezingrain"
            29 -> "icon_29rainsnowmix"
            30 -> "icon_30hot"
            31 -> "icon_31cold"
            32 -> "icon_32windy"
            33 -> "icon_33pmclear"
            34 -> "icon_34pmmostlyclear"
            35 -> "icon_35pmpartlycloudy"
            36 -> "icon_36pmintermittentclouds"
            37 -> "icon_37pmhazy"
            38 -> "icon_38pmmostlycloudy"
            39 -> "icon_39pmpartlycloudyshowers"
            40 -> "icon_40pmmostlycloudyshowers"
            41 -> "icon_41pmpartlycloudytshow"
            42 -> "icon_42pmmostlycloudytshow"
            43 -> "icon_43pmmostlylcloudyflurries"
            44 -> "icon_44pmmostlycloudysnow"
            else -> null
        }
        
        return if (resourceName != null) {
            val resourceId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
            android.util.Log.d("FiveDayAdapter", "Looking for resource: $resourceName, found ID: $resourceId")
            if (resourceId != 0) resourceId else R.drawable.image
        } else {
            android.util.Log.d("FiveDayAdapter", "No resource mapping for icon: $iconNumber, using fallback")
            R.drawable.image
        }
    }

    private fun formatDate(isoString: String): String {
        return try {
            val parsed = LocalDate.parse(isoString.substring(0, 10))
            parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        } catch (_: Exception) {
            isoString
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageViewIcon: ImageView = itemView.findViewById(R.id.imageViewIcon)
        val textViewDate: TextView = itemView.findViewById(R.id.textViewDate)
        val textViewDescription: TextView = itemView.findViewById(R.id.textViewDescription)
        val textViewMax: TextView = itemView.findViewById(R.id.textViewMax)
        val textViewMin: TextView = itemView.findViewById(R.id.textViewMin)
    }
}



