package com.shalash.escore.repository;

import com.shalash.escore.domain.News;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface NewsRepositoryWithBagRelationships {
    Optional<News> fetchBagRelationships(Optional<News> news);

    List<News> fetchBagRelationships(List<News> news);

    Page<News> fetchBagRelationships(Page<News> news);
}
