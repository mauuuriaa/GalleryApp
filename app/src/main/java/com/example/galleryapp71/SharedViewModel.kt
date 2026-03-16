package com.example.galleryapp71

import android.app.Application
import android.util.Log
import androidx.lifecycle.*
import com.example.galleryapp71.db.Category
import com.example.galleryapp71.db.Photo
import kotlinx.coroutines.*
import android.os.Handler
import android.os.Looper

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val daoSession = (application as GalleryApp).daoSession

    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories

    private val _operationResult = MutableLiveData<String>()
    val operationResult: LiveData<String> = _operationResult

    init {
        loadCategories()
    }

    @Volatile
    private var threadCancelled = false

    private var thread1: Thread? = null
    private var thread2: Thread? = null

    @Volatile
    private var isThreadSequenceRunning = false

    fun addCategoryWithThreadSequence(
        category: Category,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        threadCancelled = false
        isThreadSequenceRunning = true

        thread1 = Thread {

            try {

                Log.d("THREAD_SEQUENCE", "Поток 1 начал работу: проверка ${category.name}")

                Thread.sleep(1500)

                if (threadCancelled) return@Thread

                val count = daoSession.categoryDao.queryBuilder()
                    .where(com.example.galleryapp71.db.CategoryDao.Properties.Name.eq(category.name))
                    .count()

                if (count > 0) {

                    Handler(Looper.getMainLooper()).post {
                        onError("Категория уже существует")
                    }

                    isThreadSequenceRunning = false
                    return@Thread
                }

                if (threadCancelled) return@Thread

                Log.d("THREAD_SEQUENCE", "Поток 1 завершен -> запускаем поток 2")

                startSecondThreadForCategory(category, onSuccess, onError)

            }
            catch (e: InterruptedException) {

                Log.d("THREAD_SEQUENCE", "Поток 1 прерван (cancel)")
                return@Thread
            }
            catch (e: Exception) {

                Log.e("THREAD_SEQUENCE", "Ошибка Потока 1", e)

                Handler(Looper.getMainLooper()).post {
                    onError(e.message ?: "Ошибка потока 1")
                }

                isThreadSequenceRunning = false
            }

        }

        thread1?.start()
    }

    private fun startSecondThreadForCategory(
        category: Category,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        thread2 = Thread {

            try {

                if (threadCancelled) return@Thread

                Log.d("THREAD_SEQUENCE", "Поток 2 начал работу")

                Thread.sleep(1500)

                if (threadCancelled) return@Thread

                val id = daoSession.categoryDao.insert(category)

                category.id = id

                createPhotoStubForCategory(category)

                Handler(Looper.getMainLooper()).post {

                    loadCategories()
                    onSuccess()

                }

                Log.d("THREAD_SEQUENCE", "Поток 2 завершен")

            }
            catch (e: InterruptedException) {

                Log.d("THREAD_SEQUENCE", "Поток 2 прерван (cancel)")
            }
            catch (e: Exception) {

                Handler(Looper.getMainLooper()).post {
                    onError(e.message ?: "Ошибка потока 2")
                }

            }
            finally {

                isThreadSequenceRunning = false

            }

        }

        thread2?.start()
    }

    fun cancelThreadSequence() {

        threadCancelled = true

        thread1?.interrupt()
        thread2?.interrupt()

        thread1 = null
        thread2 = null

        isThreadSequenceRunning = false

        Log.d("THREAD_SEQUENCE", "Последовательность потоков отменена")
    }

    fun isThreadSequenceActive(): Boolean = isThreadSequenceRunning

    private val ioScope = CoroutineScope(Dispatchers.IO + Job())
    private val defaultScope = CoroutineScope(Dispatchers.Default + Job())

    private var coroutineJob1: Job? = null
    private var coroutineJob2: Job? = null

    private var isCoroutineSequenceRunning = false

    fun addCategoryWithCoroutineSequence(
        category: Category,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        isCoroutineSequenceRunning = true

        coroutineJob1 = defaultScope.launch {

            try {

                Log.d("COROUTINE_SEQUENCE", "Корутина 1 (Default)")

                val count = withContext(Dispatchers.Default) {

                    delay(1500)

                    daoSession.categoryDao.queryBuilder()
                        .where(com.example.galleryapp71.db.CategoryDao.Properties.Name.eq(category.name))
                        .count()

                }

                if (count > 0) {

                    withContext(Dispatchers.Main) {
                        onError("Категория уже существует")
                    }

                    isCoroutineSequenceRunning = false
                    return@launch
                }

                startSecondCoroutineForCategory(category, onSuccess, onError)

            }
            catch (e: CancellationException) {

                Log.d("COROUTINE_SEQUENCE", "Корутина 1 отменена")

            }
            catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Ошибка корутины 1")
                }

                isCoroutineSequenceRunning = false
            }

        }

    }

    private fun startSecondCoroutineForCategory(
        category: Category,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        coroutineJob2 = ioScope.launch {

            try {

                Log.d("COROUTINE_SEQUENCE", "Корутина 2 (IO)")

                val id = withContext(Dispatchers.IO) {

                    delay(1500)
                    daoSession.categoryDao.insert(category)

                }

                category.id = id

                withContext(Dispatchers.IO) {
                    createPhotoStubForCategory(category)
                }

                withContext(Dispatchers.Main) {

                    loadCategories()
                    onSuccess()

                }

            }
            catch (e: CancellationException) {

                Log.d("COROUTINE_SEQUENCE", "Корутина 2 отменена")

            }
            catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Ошибка корутины 2")
                }

            }
            finally {

                isCoroutineSequenceRunning = false

            }

        }

    }

    fun cancelCoroutineSequence() {

        coroutineJob1?.cancel()
        coroutineJob2?.cancel()

        ioScope.coroutineContext.cancelChildren()
        defaultScope.coroutineContext.cancelChildren()

        isCoroutineSequenceRunning = false

        Log.d("COROUTINE_SEQUENCE", "Последовательность корутин отменена")
    }

    fun isCoroutineSequenceActive(): Boolean = isCoroutineSequenceRunning

    override fun onCleared() {
        super.onCleared()

        ioScope.cancel()
        defaultScope.cancel()
    }

    fun loadCategories() {

        viewModelScope.launch(Dispatchers.IO) {

            val list = daoSession.categoryDao.loadAll()

            withContext(Dispatchers.Main) {
                _categories.value = list
            }

        }
    }

    fun removeCategory(category: Category) {

        viewModelScope.launch(Dispatchers.IO) {

            daoSession.categoryDao.delete(category)

            loadCategories()

        }

    }

    fun updateCategory(category: Category) {

        viewModelScope.launch(Dispatchers.IO) {

            daoSession.categoryDao.update(category)

            loadCategories()

        }

    }

    fun addCategory(category: Category) {

        viewModelScope.launch(Dispatchers.IO) {

            val id = daoSession.categoryDao.insert(category)

            category.id = id

            loadCategories()

        }

    }

    private fun createPhotoStubForCategory(category: Category) {

        val photo = Photo(
            id = null,
            imagePath = "",
            description = "Здесь скоро появятся фото категории '${category.name}'",
            categoryId = category.id ?: return
        )

        daoSession.photoDao.insert(photo)
    }

    fun getPhotosByCategory(categoryId: Long): List<Photo> {
        return daoSession.photoDao.getPhotosByCategory(categoryId)
    }

    fun getCategoryPhotoStub(categoryId: Long): Photo? {
        return daoSession.photoDao.getPhotosByCategory(categoryId).firstOrNull()
    }

}