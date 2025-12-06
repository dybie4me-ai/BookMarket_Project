$(function() {


	// 상단 메인 탭 전환
	var $tabItems = $('.tab-item');
	var sections = {
		library: $('#section-library'),
		order: $('#section-order'),
		profile: $('#section-profile'),
		review: $('#section-review')
	};

	$tabItems.on('click', function() {
		var $this = $(this);
		var key = $this.data('tab'); // data-tab 값 (library, order, profile, review)

		// 탭 active 처리
		$tabItems.removeClass('active');
		$this.addClass('active');

		// 섹션 show/hide
		$.each(sections, function(k, $sec) {
			$sec.removeClass('active');
		});
		if (sections[key]) {
			sections[key].addClass('active');
		}
	});


	// 구매 내역 / 찜 목록 서브 탭
	var $subTabs = $('.sub-tab');
	var subContents = {
		purchase: $('#sub-purchase'),
		wish: $('#sub-wish')
	};

	$subTabs.on('click', function() {
		var $this = $(this);
		var key = $this.data('sub'); // data-sub 값 (purchase, wish)

		// 서브 탭 active 처리
		$subTabs.removeClass('active');
		$this.addClass('active');

		// 서브 콘텐츠 show/hide
		$.each(subContents, function(k, $content) {
			$content.removeClass('active');
		});
		if (subContents[key]) {
			subContents[key].addClass('active');
		}
	});

});
