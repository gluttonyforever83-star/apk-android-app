package com.cat.colonize

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.view.*
import android.widget.*

class HomeActivity : Activity() {
    override fun onResume() {
        super.onResume()
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        val cat = getSharedPreferences("s", 0).getBoolean("cat", false)
        val px = (56 * resources.displayMetrics.density).toInt()
        val grid = GridView(this).apply { numColumns = 4; verticalSpacing = 40; setPadding(8, 80, 8, 80) }
        grid.adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(i: Int) = apps[i]
            override fun getItemId(i: Int) = i.toLong()
            override fun getView(i: Int, old: View?, parent: ViewGroup) = LinearLayout(this@HomeActivity).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                addView(ImageView(context).apply {
                    if (cat) setImageResource(R.drawable.cat) else setImageDrawable(apps[i].loadIcon(packageManager))
                }, LinearLayout.LayoutParams(px, px))
                addView(TextView(context).apply {
                    text = apps[i].loadLabel(packageManager); maxLines = 1; textSize = 12f
                    gravity = Gravity.CENTER; setTextColor(-1); setShadowLayer(4f, 0f, 0f, -16777216)
                })
            }
        }
        grid.setOnItemClickListener { _, _, i, _ ->
            val a = apps[i].activityInfo
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(ComponentName(a.packageName, a.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        setContentView(grid)
    }
}
