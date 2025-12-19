package tech.insight.minischedule;

import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.locks.LockSupport;
/**
 * ScheduleService类用于：将定时任务封装后丢给优先级队列
 **/
public class ScheduleService {
	// blockingqueue 是线程安全的队列，有好几种实现：array、linked、priority、synchronous
	static BlockingQueue<Runnable> blockingQueue = new LinkedBlockingQueue<>(100);
	// 这个60L的L是什么意思？
	private static final ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(10,100,
			60L,TimeUnit.SECONDS,blockingQueue);
	// trigger对象用于“消费”队列中的任务，面向对象---将每个对象拆分出来做一件事情，因此这个trigger其实也可以直接放在scheduleService服务中当做一个方法进行，但是拆分成对象底代码更加清晰
	Trigger trigger =  new Trigger();

	public void schedule(Runnable task,long delay) {
		Job job = new Job();
		job.setTask(task).setDelay(delay).setStartTime(System.currentTimeMillis()+delay);
		trigger.jobQueue.offer(job);
		trigger.unPark();
	}

	public Thread getTiggerThread() {
		return trigger.getTiggerThread();
	}

	/**
	* 触发器 Trigger 类：用于 消费 优先级队列中的任务，此处需要创建一个专门消费队列的线程
	**/
	class Trigger {
		private final PriorityBlockingQueue<Job> jobQueue = new PriorityBlockingQueue<>();

		Thread tiggerThread = new Thread(()->{
			while (true) {
				// 这里不能用if，线程有可能被假唤醒，所以用while
				while (jobQueue.isEmpty()) {
					LockSupport.park();
				}
				Job nextJob = jobQueue.peek();
				if(nextJob.getStartTime() > System.currentTimeMillis()) {
					LockSupport.parkUntil(nextJob.getStartTime());
				}
				if (nextJob.getStartTime() <= System.currentTimeMillis()) {
					trigger.jobQueue.offer(new Job()
							.setTask(nextJob.getTask())
							.setDelay(nextJob.getDelay())
							.setStartTime(nextJob.getStartTime()+ nextJob.getDelay()));
					threadPoolExecutor.execute(Objects.requireNonNull(jobQueue.poll()).getTask());
				}
			}
		});
		// 实例代码块，当实例对象被创建的时候会执行，也可以将其移到外层去
		// {
		// 	tiggerThread.start();
		// }

		public Thread getTiggerThread() {
			return tiggerThread;
		}
		public void unPark() {
			LockSupport.unpark(tiggerThread);
		}

	}


}
