Nguyên nhân câu lệnh UPDATE không tác động được vào CSDL là do thiếu các annotation cần thiết để Spring Data JPA hiểu
đây là một câu lệnh thay đổi dữ liệu.

Cụ thể:

* Annotation `@Query` mặc định được Spring Data JPA hiểu là câu lệnh SELECT (truy vấn dữ liệu)
* Trong khi đó, câu lệnh đang viết là UPDATE (thay đổi dữ liệu)

Vì không có annotation `@Modifying`, nên Spring không thực thi câu lệnh này như một lệnh cập nhật, mà coi nó như một
truy vấn bình thường → dẫn đến không có thay đổi nào được ghi xuống database.

Ngoài ra, method cũng chưa được đặt trong một transaction.
Trong JPA, các câu lệnh UPDATE/DELETE bắt buộc phải chạy trong transaction thì mới được commit xuống database. Nếu không
có `@Transactional`, thì dù có thực thi cũng sẽ không được lưu lại.

Do đó:

* Không có lỗi biên dịch vì cú pháp đúng
* Không có exception vì Spring vẫn xử lý method
* Nhưng dữ liệu không thay đổi vì thiếu `@Modifying` và `@Transactional`

Kết luận: Câu lệnh UPDATE không có tác dụng vì thiếu annotation để đánh dấu là câu lệnh thay đổi dữ liệu và thiếu
transaction để commit thay đổi xuống CSDL.

## Xử lý Edge Case

Hệ thống nên xử lý các trường hợp "bẫy dữ liệu" như sau:

### Trường hợp 1: orderId là số âm

* Đây là dữ liệu không hợp lệ ngay từ đầu vào
* Không nên gọi xuống database

Cách xử lý:

* Validate ở tầng Controller hoặc Service
* Nếu `orderId <= 0` thì trả về lỗi

Phản hồi đề xuất:

* HTTP 400 (Bad Request)
* Message: "orderId không hợp lệ"

---

### Trường hợp 2: Đơn hàng đã ở trạng thái DELIVERED

* Theo nghiệp vụ thực tế, đơn đã giao thành công thì không được phép hủy
* Nếu vẫn cho update sẽ gây sai lệch dữ liệu

Cách xử lý:

* Kiểm tra trạng thái đơn hàng trước khi update
* Nếu status = DELIVERED thì không thực hiện hủy

Phản hồi đề xuất:

* HTTP 409 (Conflict) hoặc 400
* Message: "Không thể hủy đơn hàng đã giao thành công"

---

## Kết luận

* Validate input sớm để tránh gọi DB không cần thiết
* Kiểm tra trạng thái nghiệp vụ trước khi update
* Trả về thông báo rõ ràng để phía Admin biết lý do không hủy được đơn

Cách này giúp hệ thống an toàn và tránh sai lệch dữ liệu trong các tình huống bất thường.

