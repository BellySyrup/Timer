# Timer for Wear OS

I started on this a few days ago, since I haven't found any wearos dev that is working on a PRS usable timer.
I'm trying to mimic the alerts used in MDTs Crush it timer.

Par time set to 120s (for ORPS stages)
Center tap the time to start timer. Audible alert to let you know the timer has started without looking.
Time counts down.

Audible and vibrate alert on 60, 30 and 10 seconds.
Audible, vibrate and alternate background/text color flash on 5,4,3,2,1 seconds.
Audible long alert on time over. Automatically resets to par time.

Tap at any time to reset the timer.

I also added the current time and battery percentage.

<img width="458" height="439" alt="image" src="https://github.com/user-attachments/assets/d40af86e-ce59-4e42-ae60-a3e263966ca3" /><img width="458" height="439" alt="image" src="https://github.com/user-attachments/assets/db7f39ff-55de-493d-9f5b-d94effae1257" />

Todo:
Being able to set par time in app. Currently, as it's only being used by me during development, I set a flag for testing that switches between 120s and 20s.

Being able to set extra alerts. I personally like the 60,30,10,5...1 alerts. This is the main feature I haven't been able to find on any other timers.

I'm using this project to learn android and wearos development. This is 100% a work in progress. 
