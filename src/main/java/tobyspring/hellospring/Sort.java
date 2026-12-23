package tobyspring.hellospring;

import java.util.Collections;
import java.util.List;

public class Sort {

    // @Test위한 임시수정
    public List<String> sortByLength(List<String> list) {
        Collections.sort(list, (o1, o2) -> o1.length() - o2.length());
        return list;
    }

//    public static void main(String[] args) {
//
//        // 간단한 전략패턴 예제
//        // 문자열 길이순으로 정렬
//        List<String> scores = Arrays.asList("z", "x", "spring", "java");
//        Collections.sort(scores, (o1, o2) -> o1.length() - o2.length());
//
//        scores.forEach(System.out::println);
//    }
}
