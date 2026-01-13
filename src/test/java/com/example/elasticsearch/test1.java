package com.example.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import com.example.elasticsearch.utils.EsUtils;
import co.elastic.clients.elasticsearch._types.Time;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.indices.*;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.elasticsearch.license.PostRequest;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.transport.endpoints.BooleanResponse;
import com.example.elasticsearch.entity.User;
import com.example.elasticsearch.utils.EsUtils;
import jdk.swing.interop.SwingInterOpUtils;
import org.elasticsearch.client.RequestOptions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.ArrayList;

@SpringBootTest
class test1 {

    @Autowired
    ElasticsearchClient elasticsearchClient;

    //创建索引
    @Test
    void contextLoads() throws IOException {
        CreateIndexRequest request=new CreateIndexRequest.Builder().index(EsUtils.EsIndex).build();

        CreateIndexResponse  response=elasticsearchClient.indices().create(request);
        System.out.println(response);
    }

    //测试是否存在
    @Test
    void exitEs() throws IOException {
        ExistsRequest request=new ExistsRequest.Builder().index(EsUtils.EsIndex).build();

        BooleanResponse exists = elasticsearchClient.indices().exists(request);
        System.out.println(exists.value());

    }

    //删除索引
    @Test
    void deleteIndex() throws IOException {
        DeleteIndexRequest request=new DeleteIndexRequest.Builder().index(EsUtils.EsIndex).build();
        DeleteIndexResponse  response=elasticsearchClient.indices().delete(request);
        System.out.println(response);
    }

    //测试添加文档
    @Test
    void addDocument() throws IOException {
        User  user=new User("zhangsan",11);
        IndexRequest<User> request=IndexRequest.of(builder ->
                builder
                        .id("1")
                        .index(EsUtils.EsIndex)
                        .document(user)
        );
        IndexResponse index = elasticsearchClient.index(request);
        System.out.println(index);
    }

    //获取文档
    @Test
    void getDocument() throws IOException {
        GetRequest request=GetRequest.of(builder -> builder.index(EsUtils.EsIndex).id("1"));
        GetResponse<User> userGetResponse = elasticsearchClient.get(request, User.class);
        System.out.println(userGetResponse);
        System.out.println(userGetResponse.source());
    }

    //更新文档
    @Test
    void updateDocument() throws IOException {
        User  user=new User("zhangsan",14);
        UpdateRequest<User, Object> request = UpdateRequest.of(builder -> builder.index(EsUtils.EsIndex).id("1").doc(user));
        UpdateResponse<User> update = elasticsearchClient.update(request,User.class);
        System.out.println(update);
        System.out.println(update.result());
    }

    //删除文档
    @Test
    void deleteDocument() throws IOException {
        DeleteRequest request=DeleteRequest.of(builder -> builder.index(EsUtils.EsIndex).id("1"));
        DeleteResponse delete = elasticsearchClient.delete(request);
        System.out.println(delete);
        System.out.println(delete.result());
    }

    //大批量添加
    @Test
    void addBulkDocument() throws IOException {
        ArrayList<User> users=new ArrayList<>();
        users.add(new User("zhangsan",13));
        users.add(new User("wangwu",15));
        users.add(new User("lisi",14));
        BulkRequest.Builder request=new BulkRequest.Builder();
        for (User user:users) {
            request.operations(operationBuilder -> operationBuilder.index(index->index.index(EsUtils.EsIndex).document(user)));
        }
        BulkResponse bulk = elasticsearchClient.bulk(request.build());
        System.out.println(bulk);
        System.out.println(bulk.took());
        System.out.println(bulk.items());
    }

    //Match查询
    @Test
    void searchByMatch() throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("zwz")
                .query(q -> q
                        .match(m -> m
                                .field("name")
                                .query("zhangsan")
                        )
                )
        );

        SearchResponse<User> response = elasticsearchClient.search(request, User.class);
        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }

    //term查询
    @Test
    void searchByTerm() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .query(q -> q
                                .term(t -> t
                                        .field("age")
                                        .value(14)
                                )
                        ),
                User.class
        );

        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }
    //Range查询
    @Test
    void searchByRange() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .query(q -> q
                                .range(r -> r
                                        .field("age")
                                        .gte(JsonData.of(10))
                                        .lte(JsonData.of(20))
                                )
                        ),
                User.class
        );

        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }

    //Bool查询
    @Test
    void searchByBool() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .query(q -> q
                                .bool(b -> b
                                        .must(m -> m.match(t -> t.field("name").query("zhangsan")))   // 必须匹配
                                        .filter(f -> f.range(r -> r.field("age").gte(JsonData.of(10)))) // 过滤条件
                                )
                        ),
                User.class
        );

        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }
    //分页加排序
    @Test
    void searchWithPaging() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .from(0)   // 起始位置
                        .size(10)  // 每页数量
                        .sort(so -> so.field(f -> f.field("age").order(SortOrder.Desc)))
                        .query(q -> q.matchAll(m -> m)),
                User.class
        );

        System.out.println("总命中: " + response.hits().total().value());
        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }

    //高亮
    @Test
    void searchWithHighlight() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .query(q -> q.match(m -> m.field("name").query("zhangsan")))
                        .highlight(h -> h
                                .fields("name", hf -> hf.preTags("<em>").postTags("</em>"))
                        ),
                User.class
        );

        response.hits().hits().forEach(hit -> {
            System.out.println("Source: " + hit.source());
            System.out.println("Highlight: " + hit.highlight());
        });
    }

    //查询所有数据
    @Test
    void searchAll() throws IOException {
        SearchResponse<User> response = elasticsearchClient.search(s -> s
                        .index("zwz")
                        .query(q -> q.matchAll(m -> m)),
                User.class
        );

        System.out.println("总数: " + response.hits().total().value());
        response.hits().hits().forEach(hit -> System.out.println(hit.source()));
    }
}
