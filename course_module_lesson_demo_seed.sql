-- Add demo modules, lessons, and lesson content to every existing course.
-- Safe to run repeatedly: existing modules, lessons, and non-empty content are preserved.

DO $demo_seed$
BEGIN
    INSERT INTO module (course_id, title, order_index)
    SELECT course.course_id,
           CASE module_order.order_index
               WHEN 1 THEN 'Module 1: Tổng quan và kiến thức nền tảng'
               WHEN 2 THEN 'Module 2: Nội dung trọng tâm'
               ELSE 'Module 3: Thực hành và tổng kết'
           END,
           module_order.order_index
    FROM course
    CROSS JOIN generate_series(1, 3) AS module_order(order_index)
    ON CONFLICT (course_id, order_index) DO NOTHING;

    INSERT INTO lesson (module_id, course_id, title, order_index)
    SELECT module.module_id,
           module.course_id,
           CASE module.order_index
               WHEN 1 THEN CASE lesson_order.order_index
                   WHEN 1 THEN 'Bài 1: Tổng quan và mục tiêu'
                   WHEN 2 THEN 'Bài 2: Các khái niệm cơ bản'
                   ELSE 'Bài 3: Ví dụ nhập môn'
               END
               WHEN 2 THEN CASE lesson_order.order_index
                   WHEN 1 THEN 'Bài 1: Nội dung trọng tâm'
                   WHEN 2 THEN 'Bài 2: Quy trình và kỹ thuật'
                   ELSE 'Bài 3: Bài tập vận dụng'
               END
               ELSE CASE lesson_order.order_index
                   WHEN 1 THEN 'Bài 1: Tình huống thực tế'
                   WHEN 2 THEN 'Bài 2: Thực hành tổng hợp'
                   ELSE 'Bài 3: Ôn tập và tự đánh giá'
               END
           END,
           lesson_order.order_index
    FROM module
    CROSS JOIN generate_series(1, 3) AS lesson_order(order_index)
    ON CONFLICT (module_id, order_index) DO NOTHING;

    UPDATE lesson
    SET content = CASE
        WHEN module.order_index = 1 AND lesson.order_index = 1 THEN
            '<h2>Mục tiêu bài học</h2><p>Bài học giới thiệu các mục tiêu chính và kiến thức nền tảng của khóa học. Hãy đọc nội dung, ghi lại những khái niệm quan trọng và liên hệ với kiến thức bạn đã biết.</p><h2>Nội dung</h2><p>Mỗi chủ đề được xây dựng từ những khái niệm cơ bản đến cách áp dụng. Trước tiên, xác định vấn đề cần giải quyết, các dữ liệu liên quan và kết quả mong đợi. Sau đó chia vấn đề thành các bước nhỏ để dễ theo dõi.</p><h2>Thực hành</h2><p>Viết lại ba điều bạn muốn đạt được sau khóa học và chuẩn bị một ví dụ đơn giản để áp dụng trong các bài tiếp theo.</p>'
        WHEN module.order_index = 1 AND lesson.order_index = 2 THEN
            '<h2>Khái niệm cơ bản</h2><p>Bài học này tổng hợp các thuật ngữ và thành phần thường gặp trong chủ đề. Nắm được ý nghĩa của từng thành phần sẽ giúp bạn hiểu cách chúng phối hợp trong một quy trình hoàn chỉnh.</p><h2>Cách tiếp cận</h2><ol><li>Xác định đầu vào và đầu ra.</li><li>Nhận diện các thành phần tham gia.</li><li>Mô tả mối liên hệ giữa các thành phần.</li><li>Kiểm tra lại kết quả bằng một ví dụ nhỏ.</li></ol><p>Không cần ghi nhớ máy móc; hãy giải thích lại khái niệm bằng lời của mình.</p>'
        WHEN module.order_index = 1 AND lesson.order_index = 3 THEN
            '<h2>Ví dụ nhập môn</h2><p>Hãy bắt đầu với một tình huống nhỏ, chỉ có một mục tiêu và một vài dữ liệu đầu vào. Mô tả từng bước xử lý, kết quả mong đợi và cách nhận biết khi kết quả chưa đúng.</p><h2>Gợi ý thực hành</h2><ul><li>Viết các bước theo thứ tự.</li><li>Thử thay đổi một dữ liệu đầu vào.</li><li>So sánh kết quả trước và sau thay đổi.</li></ul><p>Qua ví dụ này, bạn sẽ có nền tảng để tiếp tục các nội dung chuyên sâu hơn.</p>'
        WHEN module.order_index = 2 AND lesson.order_index = 1 THEN
            '<h2>Nội dung trọng tâm</h2><p>Phần này đi sâu hơn vào cách các thành phần chính phối hợp để hoàn thành một tác vụ. Hãy chú ý thứ tự xử lý, điều kiện cần kiểm tra và kết quả được tạo ra ở mỗi bước.</p><h2>Quy trình tham khảo</h2><ol><li>Chuẩn bị dữ liệu và xác định yêu cầu.</li><li>Thực hiện từng bước xử lý.</li><li>Kiểm tra các trường hợp thông thường và ngoại lệ.</li><li>Ghi nhận kết quả để có thể kiểm tra lại.</li></ol><p>Quy trình cụ thể có thể thay đổi theo tình huống, nhưng việc kiểm tra đầu vào và đầu ra luôn hữu ích.</p>'
        WHEN module.order_index = 2 AND lesson.order_index = 2 THEN
            '<h2>Quy trình và kỹ thuật</h2><p>Một cách làm hiệu quả là chia công việc thành các phần có thể kiểm tra độc lập. Sau mỗi phần, xác nhận dữ liệu vẫn hợp lệ trước khi chuyển sang bước tiếp theo.</p><h2>Khi gặp vấn đề</h2><p>Hãy tái hiện vấn đề với dữ liệu nhỏ nhất có thể, kiểm tra từng bước và ghi lại thông báo lỗi. Thay đổi một yếu tố mỗi lần sẽ giúp tìm nguyên nhân dễ hơn.</p><h2>Bài tập</h2><p>Chọn một quy trình bạn đã biết, mô tả đầu vào, các bước xử lý và tiêu chí xác nhận kết quả.</p>'
        WHEN module.order_index = 2 AND lesson.order_index = 3 THEN
            '<h2>Bài tập vận dụng</h2><p>Vận dụng kiến thức của module để giải quyết một tình huống mẫu. Trước khi bắt đầu, hãy viết rõ yêu cầu và chia việc thành các bước nhỏ.</p><ol><li>Phân tích vấn đề và dữ liệu có sẵn.</li><li>Đề xuất cách giải quyết.</li><li>Thử nghiệm với ít nhất hai trường hợp.</li><li>Đánh giá kết quả và ghi lại điểm cần cải thiện.</li></ol><p>Hãy giải thích vì sao bạn chọn cách làm đó thay vì chỉ ghi lại kết quả cuối cùng.</p>'
        WHEN module.order_index = 3 AND lesson.order_index = 1 THEN
            '<h2>Tình huống thực tế</h2><p>Trong thực tế, một yêu cầu có thể bao gồm nhiều bước và nhiều điều kiện. Bắt đầu bằng việc xác định mục tiêu, giới hạn của bài toán và những trường hợp cần xử lý.</p><h2>Phân tích tình huống</h2><p>Liệt kê các kịch bản thông thường, dữ liệu thiếu hoặc không hợp lệ, và kết quả mong đợi. Một bảng kiểm đơn giản giúp tránh bỏ sót trường hợp quan trọng.</p><p>Thảo luận cách bạn sẽ kiểm tra giải pháp trước khi đưa vào sử dụng.</p>'
        WHEN module.order_index = 3 AND lesson.order_index = 2 THEN
            '<h2>Thực hành tổng hợp</h2><p>Thực hiện một bài tập nhỏ kết hợp các nội dung đã học. Hãy xây dựng giải pháp theo từng bước và kiểm tra kết quả sau mỗi thay đổi.</p><ol><li>Mô tả yêu cầu bằng một ví dụ cụ thể.</li><li>Phác thảo các thành phần và luồng xử lý.</li><li>Thực hiện giải pháp và kiểm tra đầu ra.</li><li>Thử một trường hợp biên và điều chỉnh nếu cần.</li></ol><p>Lưu lại các quyết định quan trọng để người khác có thể hiểu và tiếp tục công việc.</p>'
        ELSE
            '<h2>Ôn tập và tự đánh giá</h2><p>Ôn lại các khái niệm, quy trình và ví dụ trong khóa học. Tự giải thích mỗi khái niệm bằng lời của mình và nêu một tình huống có thể áp dụng.</p><h2>Câu hỏi tự kiểm tra</h2><ol><li>Mục tiêu chính của nội dung vừa học là gì?</li><li>Những bước nào cần thực hiện để hoàn thành một tác vụ?</li><li>Bạn sẽ kiểm tra và xử lý trường hợp bất thường như thế nào?</li></ol><p>Ghi lại câu hỏi còn vướng mắc và xem lại các bài liên quan trước khi tiếp tục.</p>'
    END
    FROM module
    WHERE lesson.module_id = module.module_id
      AND (lesson.content IS NULL OR BTRIM(lesson.content) = '');
END
$demo_seed$;
