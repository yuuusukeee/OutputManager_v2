package com.example.outputmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.outputmanager.domain.Output;
import com.example.outputmanager.mapper.FavoriteMapper;
import com.example.outputmanager.mapper.OutputMapper;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class OutputServiceImpl implements OutputService {

    private final OutputMapper outputMapper;
    private final FavoriteMapper favoriteMapper; // ★ 追加：お気に入り検索用

    @Override
    public List<Output> findByUserAndCategory(int userId, String categoryName) {
        return outputMapper.findByUserAndCategory(userId, categoryName);
    }

    @Override
    public List<Output> findByCategoryExcludingFavorite(int userId, int categoryId) {
        return outputMapper.findByUserAndCategoryExcludeFav(userId, categoryId);
    }

    @Override
    public List<Output> findRecentByUser(int userId, int limit) {
        return outputMapper.findRecentByUser(userId, limit);
    }

    @Override
    public Output findById(Long id) {
        return outputMapper.findById(id);
    }

    @Override
    public void save(Output output) {
        outputMapper.insert(output);
    }

    @Override
    public void update(Output output) {
        outputMapper.update(output);
    }

    @Override
    public void delete(Long id) {
        outputMapper.delete(id);
    }

    // ★ 追加：検索（タイトル部分一致）
    // keyword … null/空なら無視。categoryId … null=全て, -1=お気に入り, >=1=カテゴリID
    @Override
    public List<Output> search(int userId, String keyword, Integer categoryId) {
        // カテゴリID指定（1以上）はそのまま SQL で検索
        if (categoryId != null && categoryId >= 1) {
            return outputMapper.search(keyword, categoryId, userId);
        }
        // すべて（カテゴリ未指定）
        if (categoryId == null) {
            return outputMapper.search(keyword, null, userId);
        }
        // お気に入り（-1）
        var list = favoriteMapper.selectOutputsByUser(userId);
        if (keyword == null || keyword.isBlank()) return list;
        final String kw = keyword.toLowerCase();
        return list.stream()
                .filter(o -> {
                    String t = o.getTitle();
                    return t != null && t.toLowerCase().contains(kw);
                })
                .toList();
    }
}