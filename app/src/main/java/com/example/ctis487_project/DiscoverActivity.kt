package com.example.ctis487_project

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ctis487_project.databinding.ActivityDiscoverBinding
import com.example.ctis487_project.databinding.ItemTemplateBinding
import com.example.ctis487_project.db.StudyDB
import com.example.ctis487_project.model.Course
import com.example.ctis487_project.model.StudyItem
import com.example.ctis487_project.retrofit.ApiClient
import com.example.ctis487_project.retrofit.StudyCatalog
import com.example.ctis487_project.retrofit.StudyService
import com.example.ctis487_project.retrofit.StudyTemplate
import com.example.ctis487_project.util.Constant
import com.example.ctis487_project.util.DateUtil
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DiscoverActivity : AppCompatActivity() {
    lateinit var b: ActivityDiscoverBinding
    lateinit var studyDB: StudyDB
    lateinit var studyService: StudyService
    var week = DateUtil.monday()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDiscoverBinding.inflate(layoutInflater)
        setContentView(b.root)

        studyDB = StudyDB.getInstance(this)
        studyService = ApiClient.getClient().create(StudyService::class.java)

        week = intent.getLongExtra(Constant.EXTRA_WEEK, DateUtil.monday())
        b.tvTargetWeek.text = DateUtil.span(week)

        b.btnBack.setOnClickListener { finish() }
        b.btnFetchCatalog.setOnClickListener { downloadCatalog() }

        //download the JSON when the screen opens
        downloadCatalog()
    }

    //RETROFIT: download templates + tips
    fun downloadCatalog() {
        b.tvOnlineStatus.text = getString(R.string.loading_catalog)
        val request = studyService.getCatalog()
        request.enqueue(object : Callback<StudyCatalog> {
            override fun onFailure(call: Call<StudyCatalog>, t: Throwable) {
                //no internet or server error; the local plan in Room still works
                b.tvOnlineStatus.text = getString(R.string.offline_notice)
            }

            override fun onResponse(call: Call<StudyCatalog>, response: Response<StudyCatalog>) {
                if (response.isSuccessful && response.body() != null) {
                    showCatalog(response.body()!!)
                    b.tvOnlineStatus.text = getString(R.string.catalog_online)
                } else {
                    b.tvOnlineStatus.text = getString(R.string.offline_notice)
                }
            }
        })
    }

    fun showCatalog(catalog: StudyCatalog) {
        //tips
        var tipsText = ""
        for (i in catalog.tips.indices) {
            tipsText += (i + 1).toString() + ". " + catalog.tips[i] + "\n\n"
        }
        b.tvTips.text = tipsText.trim()

        //one card for each template
        b.templatesContainer.removeAllViews()
        for (template in catalog.templates) {
            val itemBinding = ItemTemplateBinding.inflate(LayoutInflater.from(this), b.templatesContainer, false)
            itemBinding.tvTemplateName.text = template.name
            itemBinding.tvTemplateDescription.text = template.description
            itemBinding.tvTemplateCount.text = getString(R.string.template_count, template.tasks.size)
            itemBinding.btnApplyTemplate.setOnClickListener {
                applyTemplate(template)
            }
            b.templatesContainer.addView(itemBinding.root)
        }
    }

    //adds all tasks of the template to the selected week (Room)
    fun applyTemplate(template: StudyTemplate) {
        AlertDialog.Builder(this)
            .setTitle(R.string.apply_template)
            .setMessage(getString(R.string.apply_template_message, template.tasks.size, DateUtil.span(week)))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.add_items) { _, _ ->
                val dao = studyDB.studyDAO()
                var added = 0
                studyDB.runInTransaction(Runnable {
                    val existing = dao.itemsForImport(week).toMutableList()
                    for (task in template.tasks) {
                        val duplicate = existing.any {
                            it.course == task.course && it.topic == task.topic &&
                                it.dayOfWeek == task.day && it.type == task.type &&
                                it.durationMin == task.durationMin && it.priority == task.priority
                        }
                        if (duplicate) continue
                        dao.insertCourse(Course(task.course))
                        val item = StudyItem(0, week, task.day, task.course, task.topic,
                            task.type, task.durationMin, task.priority, null, "", false)
                        dao.insertItem(item)
                        existing.add(item)
                        added++
                    }
                })
                val message = if (added == 0) R.string.duplicate_notice else R.string.template_added
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
