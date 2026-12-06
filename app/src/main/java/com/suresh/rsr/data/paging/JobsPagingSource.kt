package com.suresh.rsr.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.suresh.rsr.data.model.Upload
import kotlinx.coroutines.tasks.await

/**
 * Firestore cursor-based paging source for job listings.
 *
 * Key = DocumentSnapshot of the last item in the page (used as startAfter cursor).
 * Ordering is handled by the caller via [query] (expected: createdAt DESC).
 */
class JobsPagingSource(
    private val query: Query
) : PagingSource<DocumentSnapshot, Upload>() {

    override suspend fun load(params: LoadParams<DocumentSnapshot>): LoadResult<DocumentSnapshot, Upload> {
        return try {
            val pageQuery = if (params.key == null) {
                query.limit(params.loadSize.toLong())
            } else {
                query.startAfter(params.key!!).limit(params.loadSize.toLong())
            }

            val snapshot = pageQuery.get().await()
            val uploads = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Upload::class.java)
            }

            val nextKey = if (snapshot.documents.size < params.loadSize) null
                          else snapshot.documents.last()

            LoadResult.Page(
                data = uploads,
                prevKey = null,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    // Restarting pagination from the beginning is correct here because
    // DocumentSnapshot cursors are not serialisable across process death.
    override fun getRefreshKey(state: PagingState<DocumentSnapshot, Upload>): DocumentSnapshot? = null
}
