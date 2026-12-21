package com.suresh.rsr.data.paging

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.suresh.rsr.data.model.Job
import kotlinx.coroutines.tasks.await

/**
 * Firestore cursor-based paging source for job listings.
 *
 * Key   = DocumentSnapshot of the last item on the page (startAfter cursor).
 * Value = [Job] — superset of the legacy Upload; old documents without new
 *         fields deserialise correctly because all enhanced fields are nullable/defaulted.
 *
 * The [query] is provided by the caller, allowing:
 *  – HomeViewModel   : active jobs filtered by status == "active", ordered by createdAt DESC
 *  – AdminViewModel  : all jobs (no status filter)
 *  – EmployeeVM      : .whereEqualTo("createdByEmployeeId", uid)
 */
class JobsPagingSource(
    private val query: Query,
    private val hideExpiredByInterviewDate: Boolean = false
) : PagingSource<DocumentSnapshot, Job>() {

    override suspend fun load(params: LoadParams<DocumentSnapshot>): LoadResult<DocumentSnapshot, Job> {
        val isFirstPage = params.key == null
        Log.d(TAG, "load: isFirstPage=$isFirstPage loadSize=${params.loadSize}")
        return try {
            val pageQuery = if (isFirstPage) {
                query.limit(params.loadSize.toLong())
            } else {
                query.startAfter(params.key!!).limit(params.loadSize.toLong())
            }

            val snapshot = try {
                pageQuery.get(Source.SERVER).await()
            } catch (offline: Exception) {
                pageQuery.get(Source.CACHE).await()
            }
            val now  = System.currentTimeMillis()
            val jobs = snapshot.documents
                .mapNotNull { it.toObject(Job::class.java) }
                .filter { job ->
                    if (!hideExpiredByInterviewDate) return@filter true
                    val iDate = job.interviewDate
                    iDate == null || iDate >= now
                }

            Log.d(TAG, "load: success — fetched ${jobs.size} jobs (docsReturned=${snapshot.documents.size})")
            jobs.forEachIndexed { i, job ->
                Log.v(TAG, "  [$i] id=${job.id} status=${job.status} title=${job.displayTitle()}")
            }

            val nextKey = if (snapshot.documents.size < params.loadSize) null
                          else snapshot.documents.last()

            Log.d(TAG, "load: hasNextPage=${nextKey != null}")
            LoadResult.Page(data = jobs, prevKey = null, nextKey = nextKey)
        } catch (e: Exception) {
            Log.e(TAG, "load: FAILED — ${e.javaClass.simpleName}: ${e.message}", e)
            LoadResult.Error(e)
        }
    }

    // DocumentSnapshot cursors are not serialisable across process death.
    override fun getRefreshKey(state: PagingState<DocumentSnapshot, Job>): DocumentSnapshot? = null

    companion object {
        private const val TAG = "JobsPagingSource"
    }
}
