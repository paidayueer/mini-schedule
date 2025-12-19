package tech.insight.minischedule;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MiniScheduleApplication {

	/**
	 * main线程用于将定时任务丢给 scheduleService
	**/
	public static void main(String[] args) throws InterruptedException {
		// SSS: milliseconds
		DateTimeFormatter dataTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss SSS");
		System.out.println("添加一个每1000毫秒打印一个定时任务");
		// 单例
		ScheduleService scheduleService = new ScheduleService();
		scheduleService.schedule(()->{
			System.out.println(LocalDateTime.now().format(dataTimeFormatter)+" 这是 1000毫秒一次的");
		},1000);
		Thread.sleep(2000);
		System.out.println("添加一个每2000毫秒打印一个定时任务");
		scheduleService.schedule(()->{
			System.out.println(LocalDateTime.now().format(dataTimeFormatter)+" 这是 2000毫秒一次的");
		},2000);
		// scheduleService::run 是方法引用，runnable类型； scheduleService.run()是方法调用，直接调用该方法
		// new Thread(scheduleService::run).start();
		scheduleService.getTiggerThread().start();
	}

}
