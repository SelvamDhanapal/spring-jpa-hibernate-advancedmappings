package com.example.advancedjpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.advancedjpa.dao.AppDAO;
import com.example.advancedjpa.entity.Course;
import com.example.advancedjpa.entity.Instructor;
import com.example.advancedjpa.entity.InstructorDetail;
import com.example.advancedjpa.entity.Review;
import com.example.advancedjpa.entity.Student;

@SpringBootApplication
public class AdvancedjpaApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdvancedjpaApplication.class, args);
	}

	@Bean
	public CommandLineRunner commandLineRunner(AppDAO appDAO) {
		return runner -> {
			// createInstructor(appDAO);
			// findInstructor(appDAO);
			// deleteInstructor(appDAO);
			// findInstructorDetail(appDAO);
			// deleteInstructorDetail(appDAO);

			// createInstructorWithCourses(appDAO);
			// findInstructorWithCourses(appDAO);
			// findCoursesForInstructor(appDAO);
			// findInstructorWithCoursesJoinFetch(appDAO);

			// updateInstructor(appDAO);
			// updateCourse(appDAO);
			// deleteCourse(appDAO);

			// createCourseAndReviews(appDAO);
			// retrieveCourseAndReviews(appDAO);
			// deleteCourseAndReviews(appDAO);

			// createCourseAndStudents(appDAO);
			// findCourseAndStudents(appDAO);
			// findStudentAndCourses(appDAO);
			// addMoreCoursesForStudent(appDAO);

			// deleteCourse(appDAO);
			deleteStudent(appDAO);
		};
	}

	private void deleteStudent(AppDAO appDAO) {
		System.out.println("Deleting Student by Id");
		appDAO.deleteStudentById(1);
		System.out.println("Done");
	}

	private void addMoreCoursesForStudent(AppDAO appDAO) {
		Student student = appDAO.findStudentAndCoursesByStudentId(2);

		Course tCourse = new Course("Rubik's cube");
		Course tCourse2 = new Course("Game Dev");

		student.addCourse(tCourse);
		student.addCourse(tCourse2);

		System.out.println("Updating Student: " + student);
		System.out.println("Associated Courses: " + student.getCourses());

		appDAO.update(student);
		System.out.println("Done");
	}

	private void findStudentAndCourses(AppDAO appDAO) {
		Student student = appDAO.findStudentAndCoursesByStudentId(2);
		System.out.println("Student:: " + student);
		System.out.println("Courses: " + student.getCourses());
		System.out.println("Done");
	}

	private void findCourseAndStudents(AppDAO appDAO) {
		Course course = appDAO.findCourseAndStudentsByCourseId(10);
		System.out.println("Course:: " + course);
		System.out.println("Students: " + course.getStudents());
		System.out.println("Done");
	}

	private void createCourseAndStudents(AppDAO appDAO) {
		Course course = new Course("Pacman-how to score million points");

		Student student1 = new Student("Paul", "Susovan", "paul@code.com");
		Student student2 = new Student("Debesh", "Panda", "debesh@code.com");

		course.addStudent(student1);
		course.addStudent(student2);

		System.out.println("Saving course: " + course);
		System.out.println("Saving students: " + course.getStudents());

		appDAO.save(course);

		System.out.println("Done");
	}

	private void deleteCourseAndReviews(AppDAO appDAO) {
		appDAO.deleteCourseById(10);
		System.out.println("Done");
	}

	private void retrieveCourseAndReviews(AppDAO appDAO) {
		Course course = appDAO.findCourseAndReviewsByCourseId(10);

		System.out.println("Course:: " + course);
		System.out.println("Reviews: " + course.getReviews());
	}

	private void createCourseAndReviews(AppDAO appDAO) {
		Course course = new Course("Pacman-how to score");

		course.add(new Review("Great course"));
		course.add(new Review("Not Good"));

		System.out.println("Saving the course");
		appDAO.save(course);
		System.out.println("Done");
	}

	private void deleteCourse(AppDAO appDAO) {
		int courseId = 10;

		System.out.println("Deleting course by Id: " + courseId);
		appDAO.deleteCourseById(courseId);

		System.out.println("Done");
	}

	private void updateCourse(AppDAO appDAO) {
		int courseId = 10;

		System.out.println("Finding course by Id: " + courseId);
		Course course = appDAO.findCourseById(courseId);

		System.out.println("Updating course by Id: " + courseId);
		course.setTitle("Enjoy Simple Things");

		appDAO.update(course);
		System.out.println("Done");

	}

	private void updateInstructor(AppDAO appDAO) {
		int id = 1;
		System.out.println("Finding Instructor By Id : " + id);

		Instructor instructor = appDAO.findInstructorById(id);

		System.out.println("Updating Instructor By Id : " + id);
		instructor.setLastName("TESTER");

		appDAO.update(instructor);
		System.out.println("Done");
	}

	private void findInstructorWithCoursesJoinFetch(AppDAO appDAO) {
		int id = 1;
		System.out.println("Finding Instructor with id: " + id);

		Instructor instructor = appDAO.findInstructorByIdJoinFetch(id);
		System.out.println("Instructor: " + instructor);
		System.out.println("The associated courses: " + instructor.getCourses());

		System.out.println("Done.");

	}

	private void findCoursesForInstructor(AppDAO appDAO) {
		int id = 1;
		Instructor instructor = appDAO.findInstructorById(id);

		System.out.println("Instructor:: " + instructor);

		System.out.println("Courses:: " + appDAO.findCoursesByInstructorId(instructor.getId()));
		System.out.println("Done");
	}

	private void findInstructorWithCourses(AppDAO appDAO) {
		int id = 1;
		Instructor instructor = appDAO.findInstructorById(id);

		System.out.println("Instructor:: " + instructor);

		System.out.println("Instructor:: " + instructor.getCourses());
		System.out.println("Done");
	}

	private void createInstructorWithCourses(AppDAO appDAO) {
		Instructor instructor = new Instructor("Susovan", "Paul", "susovan@code.com");

		InstructorDetail instructorDetail = new InstructorDetail("youtube", "VideoGames");

		instructor.setInstructorDetail(instructorDetail);

		Course course1 = new Course("Games-Ultimate Guide");
		Course course2 = new Course("Pinball-Master Class");

		instructor.add(course1);
		instructor.add(course2);

		System.out.println("Saving Instructor::" + instructor);
		System.out.println("Saving Courses::" + instructor.getCourses());

		appDAO.save(instructor);
		System.out.println("Done!!");
	}

	private void deleteInstructorDetail(AppDAO appDAO) {
		appDAO.deleteInstructorDetailById(4);
	}

	private void findInstructorDetail(AppDAO appDAO) {
		InstructorDetail instructorDetail = appDAO.findInstructorDetailById(2);
		System.out.println("Instructor Detail:: " + instructorDetail);

		System.out.println("Instructor:: " + instructorDetail.getInstructor());
		System.out.println("Done.");
	}

	private void deleteInstructor(AppDAO appDAO) {
		appDAO.deleteInstructorById(1);
	}

	private void findInstructor(AppDAO appDAO) {
		int id = 2;

		Instructor instructor = appDAO.findInstructorById(id);
		System.out.println("Instructor:: " + instructor);

	}

	private void createInstructor(AppDAO appDAO) {
		Instructor instructor = new Instructor("Madhu", "Patel", "madhu@code.com");

		InstructorDetail instructorDetail = new InstructorDetail("youtube", "Guitar");

		instructor.setInstructorDetail(instructorDetail);
		System.out.println("Saving Instructor::" + instructor);

		appDAO.save(instructor);
		System.out.println("Done!!");

	}
}
