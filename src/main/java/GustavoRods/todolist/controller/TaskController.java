package GustavoRods.todolist.controller;

import GustavoRods.todolist.model.TaskModel;
import GustavoRods.todolist.repository.TaskRepository;
import GustavoRods.todolist.utils.Utils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.SimpleAsyncTaskScheduler;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @PostMapping("/")
    public ResponseEntity create(@RequestBody TaskModel taskModel, HttpServletRequest request) {
        var idUser = request.getAttribute("idUser");
        taskModel.setIdUser((UUID) idUser);

        var CurrentDate = LocalDateTime.now();
        if(CurrentDate.isAfter(taskModel.getStartAt()) || CurrentDate.isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Start date and end date must be after the current date");
        }

        if(taskModel.getStartAt().isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Start date is bigger than end date");
        }

        var tasks = this.taskRepository.save(taskModel);
        return ResponseEntity.status(HttpStatus.OK).body(tasks);
    }

    @GetMapping("/")
    public List<TaskModel> list (HttpServletRequest request) {
        var idUser = request.getAttribute("idUser");
        var tasks = this.taskRepository.findByIdUser((UUID) idUser);
        return tasks;
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestBody TaskModel taskModel, @PathVariable UUID id, HttpServletRequest request) {
        var tasks = this.taskRepository.findById(id).orElse(null);

        if(tasks == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Task not found");
        }

        var idUser = request.getAttribute("idUser");

        if (!tasks.getIdUser().equals(idUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User haven't permission to update task");
        }

        Utils.copyNullProperties(taskModel, tasks);
        var taskUpdated = this.taskRepository.save(tasks);
        return ResponseEntity.status(HttpStatus.OK).body(taskUpdated);
    }
}
