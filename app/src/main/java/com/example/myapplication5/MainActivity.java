package com.example.myapplication5;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerViewNews;
    private ProgressBar progressBar;
    private TextView textViewStatus;
    private TextView textViewErrorBanner;

    private NewsAdapter adapter;
    private NewsCache newsCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerViewNews = findViewById(R.id.recyclerViewNews);
        progressBar = findViewById(R.id.progressBar);
        textViewStatus = findViewById(R.id.textViewStatus);
        textViewErrorBanner = findViewById(R.id.textViewErrorBanner);

        newsCache = new NewsCache(this);

        // Адаптер создаётся ОДИН раз за жизненный цикл Activity
        adapter = new NewsAdapter();
        recyclerViewNews.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNews.setAdapter(adapter);

        // Pull-to-refresh: при каждом свайпе обновляем данные,
        // но адаптер не пересоздаём
        swipeRefreshLayout.setOnRefreshListener(() -> loadNews(false));

        // Первичная загрузка
        loadNews(true);
    }

    private void loadNews(final boolean isInitialLoad) {
        if (isInitialLoad) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            swipeRefreshLayout.setRefreshing(true);
        }
        textViewStatus.setVisibility(View.GONE);
        textViewErrorBanner.setVisibility(View.GONE);

        RetrofitClient.getInstance().getNewsApi().getNews()
                .enqueue(new Callback<List<NewsItem>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<NewsItem>> call,
                                           @NonNull Response<List<NewsItem>> response) {
                        hideProgress();

                        if (!response.isSuccessful()) {
                            handleError();
                            return;
                        }

                        List<NewsItem> body = response.body();
                        if (body == null || body.isEmpty()) {
                            showEmpty();
                            return;
                        }

                        // Успех: сохраняем в кэш и показываем
                        newsCache.save(body);
                        showContent(body);
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<NewsItem>> call,
                                          @NonNull Throwable t) {
                        hideProgress();
                        handleError();
                    }
                });
    }

    private void hideProgress() {
        progressBar.setVisibility(View.GONE);
        swipeRefreshLayout.setRefreshing(false);
    }

    private void showContent(List<NewsItem> items) {
        textViewErrorBanner.setVisibility(View.GONE);
        textViewStatus.setVisibility(View.GONE);
        recyclerViewNews.setVisibility(View.VISIBLE);
        adapter.setItems(items);
    }

    private void showEmpty() {
        textViewErrorBanner.setVisibility(View.GONE);
        recyclerViewNews.setVisibility(View.GONE);
        textViewStatus.setVisibility(View.VISIBLE);
        textViewStatus.setText(R.string.empty_feed);
        adapter.setItems(new ArrayList<>());
    }

    private void handleError() {
        List<NewsItem> cached = newsCache.load();
        if (!cached.isEmpty()) {
            // Показываем кэш + плашку сверху, ничего не перекрывается
            recyclerViewNews.setVisibility(View.VISIBLE);
            textViewStatus.setVisibility(View.GONE);
            adapter.setItems(cached);

            textViewErrorBanner.setVisibility(View.VISIBLE);
            textViewErrorBanner.setText(R.string.error_network);
        } else {
            // Кэша нет — показываем ошибку по центру
            textViewErrorBanner.setVisibility(View.GONE);
            recyclerViewNews.setVisibility(View.GONE);
            adapter.setItems(new ArrayList<>());

            textViewStatus.setVisibility(View.VISIBLE);
            textViewStatus.setText(R.string.error_no_cache);
        }
    }
}