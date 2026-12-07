package com.example.ams.service;

import com.example.ams.dao.ClassDAO;
import com.example.ams.entity.ClassEntity;
import com.example.ams.entity.Subject;
import com.example.ams.dto.ClassSubjectDTO;

import java.util.List;

/**
 * Service xử lý các nghiệp vụ liên quan đến quản lý Lớp học (Class Management).
 * 
 * @author QuynhDNHE194681
 */
public class ClassService {
    private ClassDAO classDAO;

    /**
     * Khởi tạo ClassService cùng ClassDAO.
     * 
     * @author QuynhDNHE194681
     */
    public ClassService() {
        this.classDAO = new ClassDAO();
    }

    // ===== Teacher: chỉ READ lớp được phân công =====
    /**
     * Lấy danh sách toàn bộ các lớp mà giảng viên được phân công.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByTeacher(int teacherId) {
        return classDAO.findByTeacher(teacherId);
    }

    /**
     * Lấy danh sách lớp của giảng viên theo bộ lọc từ khóa, trạng thái và học kỳ.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByTeacherWithFilter(int teacherId, String keyword, String status, Integer semesterId) {
        return classDAO.findByTeacherWithFilter(teacherId, keyword, status, semesterId);
    }

    /**
     * Lấy danh sách lớp của giảng viên theo từ khóa và trạng thái.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByTeacherWithFilter(int teacherId, String keyword, String status) {
        return classDAO.findByTeacherWithFilter(teacherId, keyword, status, null);
    }

    /**
     * Kiểm tra xem giảng viên có được phân công phụ trách lớp học hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isTeacherAssignedToClass(int classId, int teacherId) {
        return classDAO.isTeacherAssignedToClass(classId, teacherId);
    }

    /**
     * Lấy danh sách các môn học và giảng viên phụ trách của một lớp.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassSubjectDTO> findClassSubjects(int classId) {
        return classDAO.findClassSubjects(classId);
    }

    // ===== Student: chỉ READ lớp mình tham gia =====
    /**
     * Lấy danh sách các lớp mà sinh viên đang theo học.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByStudent(int studentId) {
        return classDAO.findByStudentWithFilter(studentId, null, null);
    }

    /**
     * Lấy danh sách lớp sinh viên theo học với bộ lọc từ khóa, trạng thái và học kỳ.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByStudentWithFilter(int studentId, String keyword, String status, Integer semesterId) {
        return classDAO.findByStudentWithFilter(studentId, keyword, status, semesterId);
    }

    /**
     * Lấy danh sách lớp sinh viên theo học với bộ lọc từ khóa và trạng thái.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByStudentWithFilter(int studentId, String keyword, String status) {
        return classDAO.findByStudentWithFilter(studentId, keyword, status, null);
    }

    /**
     * Kiểm tra sinh viên có đang tham gia lớp học hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isStudentEnrolled(int classId, int studentId) {
        return classDAO.isStudentEnrolled(classId, studentId);
    }

    // ===== Expert: Tạo / Sửa / Phân công lớp học =====
    /**
     * Lấy toàn bộ danh sách lớp học trong hệ thống.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAllClasses() {
        return classDAO.findAll();
    }

    /**
     * Lấy danh sách lớp thuộc các môn do Subject Expert phụ trách kèm bộ lọc chi tiết.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByExpertWithFilter(int expertId, String keyword, String status, Integer subjectId, Integer teacherId, Integer semesterId) {
        return classDAO.findByExpertWithFilter(expertId, keyword, status, subjectId, teacherId, semesterId);
    }

    /**
     * Lấy toàn bộ danh sách lớp thuộc các môn do Subject Expert phụ trách.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findClassesByExpert(int expertId) {
        return classDAO.findByExpert(expertId);
    }

    /**
     * Kiểm tra xem Expert có phụ trách bất kỳ môn học nào trong lớp này hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isExpertAssignedToClass(int classId, int expertId) {
        return classDAO.isExpertAssignedToClass(classId, expertId);
    }

    /**
     * Lấy danh sách các môn học đang ACTIVE mà Expert phụ trách.
     * 
     * @author QuynhDNHE194681
     */
    public List<Subject> findActiveSubjectsByExpert(int expertId) {
        return classDAO.findActiveSubjectsByExpert(expertId);
    }

    /**
     * Lấy toàn bộ danh sách lớp học theo bộ lọc (keyword, status, môn học, giảng viên, học kỳ).
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAllClassesWithFilter(String keyword, String status, Integer subjectId, Integer teacherId, Integer semesterId) {
        return classDAO.findAllWithFilter(keyword, status, subjectId, teacherId, semesterId);
    }

    /**
     * Lấy toàn bộ danh sách lớp học theo bộ lọc không phân biệt học kỳ.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAllClassesWithFilter(String keyword, String status, Integer subjectId, Integer teacherId) {
        return classDAO.findAllWithFilter(keyword, status, subjectId, teacherId, null);
    }

    /**
     * Lấy thông tin chi tiết của một lớp học theo ID.
     * 
     * @author QuynhDNHE194681
     */
    public ClassEntity getClassDetail(int classId) {
        return classDAO.findById(classId);
    }

    /**
     * Lấy thông tin chi tiết lớp học theo ID và ID giảng viên.
     * 
     * @author QuynhDNHE194681
     */
    public ClassEntity getClassDetail(int classId, int teacherId) {
        return classDAO.findById(classId, teacherId);
    }

    /**
     * Expert & Admin tạo lớp mới (có semester_id, môn học & giảng viên phụ trách).
     * 
     * @author QuynhDNHE194681
     */
    public boolean createClass(ClassEntity cls) {
        return classDAO.createClass(cls);
    }

    /**
     * Tạo lớp mới và trả về class_id vừa tạo.
     * 
     * @author QuynhDNHE194681
     */
    public int createClassAndReturnId(ClassEntity cls) {
        return classDAO.createClassAndReturnId(cls);
    }

    /**
     * Expert & Admin cập nhật thông tin lớp.
     * 
     * @author QuynhDNHE194681
     */
    public boolean updateClass(ClassEntity cls) {
        return classDAO.updateClass(cls);
    }

    /**
     * Phân công thêm môn và giảng viên vào lớp.
     * 
     * @author QuynhDNHE194681
     */
    public boolean assignSubjectAndTeacher(int classId, int subjectId, int teacherId) {
        return classDAO.assignSubjectAndTeacher(classId, subjectId, teacherId);
    }

    /**
     * Xóa môn và giảng viên khỏi lớp.
     * 
     * @author QuynhDNHE194681
     */
    public boolean removeSubjectAndTeacher(int classId, int subjectId, int teacherId) {
        return classDAO.removeSubjectAndTeacher(classId, subjectId, teacherId);
    }

    /**
     * Xoá lớp theo classId (chỉ cho phép khi lớp chưa có sinh viên đăng ký).
     * 
     * @author QuynhDNHE194681
     */
    public boolean deleteClass(int classId) {
        return classDAO.deleteClass(classId);
    }

    /**
     * Backward compat — delegate sang deleteClass(int).
     * 
     * @author QuynhDNHE194681
     */
    public boolean deleteClass(int classId, int teacherId) {
        return classDAO.deleteClass(classId);
    }

    /**
     * Kiểm tra xem mã lớp đã tồn tại hay chưa.
     * 
     * @author QuynhDNHE194681
     */
    public boolean existsClassCode(String classCode) {
        return classDAO.existsClassCode(classCode);
    }

    /**
     * Kiểm tra mã lớp đã tồn tại chưa (loại trừ ID lớp hiện tại khi cập nhật).
     * 
     * @author QuynhDNHE194681
     */
    public boolean existsClassCode(String classCode, int excludeClassId) {
        return classDAO.existsClassCode(classCode, excludeClassId);
    }

    /**
     * Lấy toàn bộ danh sách môn học trong hệ thống.
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Subject> findAllSubjects() {
        return classDAO.findAllSubjects();
    }

    /**
     * Lấy danh sách các môn học đang hoạt động (ACTIVE).
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Subject> findActiveSubjects() {
        return classDAO.findActiveSubjects();
    }

    /**
     * Lấy toàn bộ danh sách học kỳ trong hệ thống.
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Semester> findAllSemesters() {
        return classDAO.findAllSemesters();
    }

    /**
     * Lấy danh sách các học kỳ đang hoạt động hoặc sắp diễn ra (ACTIVE / UPCOMING).
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Semester> findActiveSemesters() {
        return classDAO.findActiveSemesters();
    }
}
