package com.finsight.tracker.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.finsight.tracker.data.database.entity.parentNameOf
import com.finsight.tracker.data.preferences.UserPreferencesRepository
import com.finsight.tracker.data.repository.CategoryRepository
import com.finsight.tracker.domain.challenges.challengeRows
import com.finsight.tracker.domain.challenges.inboxReadBefore
import com.finsight.tracker.domain.challenges.namedAsNow
import com.finsight.tracker.domain.challenges.progress
import com.finsight.tracker.domain.review.PeriodReviewLoader
import com.finsight.tracker.ui.icons.CategoryMapping
import com.finsight.tracker.utils.BackgroundAccessState
import com.finsight.tracker.utils.canReadSms
import com.finsight.tracker.utils.canReceiveSms
import com.finsight.tracker.utils.inAppLanguage
import com.finsight.tracker.utils.isBackgroundRestricted
import com.finsight.tracker.utils.trackingProblem
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/**
 * Works out the Plan challenge's days the way Plan does (same rows, same tracking and
 * inbox checks) and redraws the Challenge widget. Enqueued when the stored challenge or
 * the scan cursor changes (FinSightApplication observes both), with the other widgets via
 * [WidgetRefresher], and on the widget's update period, which also moves it past midnight.
 * It only reads: recording a finished run, and the inbox read that settles unread days,
 * stay with the app.
 */
@HiltWorker
class ChallengeWidgetUpdateWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferences: UserPreferencesRepository,
    private val loader: PeriodReviewLoader,
    private val categoryRepository: CategoryRepository,
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val WORK_NAME = "challenge_widget_update"

        fun enqueueOneShot(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME, ExistingWorkPolicy.REPLACE, OneTimeWorkRequestBuilder<ChallengeWidgetUpdateWorker>().build()
            )
        }
    }

    override suspend fun doWork(): Result = try {
        val ctx = applicationContext
        // Every transaction change asks; with no Challenge widget placed there's nothing to draw.
        if (GlanceAppWidgetManager(ctx).getGlanceIds(ChallengeWidget::class.java).isEmpty()) return Result.success()
        val stored = preferences.challenges.first()
        val categories = categoryRepository.getAllCategories().first()
        val progress = stored.active?.let { run ->
            val today = LocalDate.now()
            // Before the rows: a scan saves its rows, then moves the cursor. Read the other
            // way round, a scan ending in between pairs old rows with the new cursor and
            // counts its days clean.
            val readFirst = readBefore()
            // The profile it was started under, whichever is selected now.
            val rows = loader.scopedRows(run.start, maxOf(run.end, today), flowOf(run.profileId)).first()
            // And again after: a Rebuild that started in between owes the window from before
            // it deletes rows, so the rows just read may be missing days the first read counted.
            val readBefore = minOf(readFirst, readBefore())
            val tracking = trackingProblem(
                ctx.canReadSms() && ctx.canReceiveSms(),
                BackgroundAccessState(backgroundRestricted = ctx.isBackgroundRestricted()),
            ) == null
            // Like Plan: the week's category stays itself after it's moved under a parent.
            val current = run.namedAsNow(categories)
            current.progress(challengeRows(rows, categories.parentNameOf(), keep = current.categoryName), today, tracking = tracking, inboxReadBefore = readBefore)
        }
        val language = ctx.inAppLanguage()
        val snapshot = challengeWidgetSnapshot(stored, progress) { name ->
            CategoryMapping.labelRes(name, categories)?.let(language::getString) ?: name
        }
        ChallengeWidgetDataStore.update(ctx, snapshot)
        ChallengeWidget().updateAll(ctx)
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }

    /** The day before which the inbox has been read; nothing while a scan owes the whole window. */
    private suspend fun readBefore() = inboxReadBefore(
        preferences.getLastScanTimestamp().first(),
        preferences.lastScanRecord.first()?.owesFullWindow == true,
    )
}
